package ca.sheridancollege.janishre.web.rest;

import static ca.sheridancollege.janishre.domain.PhoneAsserts.*;
import static ca.sheridancollege.janishre.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ca.sheridancollege.janishre.IntegrationTest;
import ca.sheridancollege.janishre.domain.Phone;
import ca.sheridancollege.janishre.repository.PhoneRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link PhoneResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PhoneResourceIT {

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/phones";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PhoneRepository phoneRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPhoneMockMvc;

    private Phone phone;

    private Phone insertedPhone;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Phone createEntity() {
        return new Phone().phone(DEFAULT_PHONE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Phone createUpdatedEntity() {
        return new Phone().phone(UPDATED_PHONE);
    }

    @BeforeEach
    public void initTest() {
        phone = createEntity();
    }

    @AfterEach
    public void cleanup() {
        if (insertedPhone != null) {
            phoneRepository.delete(insertedPhone);
            insertedPhone = null;
        }
    }

    @Test
    @Transactional
    void createPhone() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Phone
        var returnedPhone = om.readValue(
            restPhoneMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phone)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Phone.class
        );

        // Validate the Phone in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertPhoneUpdatableFieldsEquals(returnedPhone, getPersistedPhone(returnedPhone));

        insertedPhone = returnedPhone;
    }

    @Test
    @Transactional
    void createPhoneWithExistingId() throws Exception {
        // Create the Phone with an existing ID
        phone.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPhoneMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phone)))
            .andExpect(status().isBadRequest());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllPhones() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        // Get all the phoneList
        restPhoneMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(phone.getId().intValue())))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)));
    }

    @Test
    @Transactional
    void getPhone() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        // Get the phone
        restPhoneMockMvc
            .perform(get(ENTITY_API_URL_ID, phone.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(phone.getId().intValue()))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE));
    }

    @Test
    @Transactional
    void getNonExistingPhone() throws Exception {
        // Get the phone
        restPhoneMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPhone() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phone
        Phone updatedPhone = phoneRepository.findById(phone.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPhone are not directly saved in db
        em.detach(updatedPhone);
        updatedPhone.phone(UPDATED_PHONE);

        restPhoneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedPhone.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedPhone))
            )
            .andExpect(status().isOk());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPhoneToMatchAllProperties(updatedPhone);
    }

    @Test
    @Transactional
    void putNonExistingPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(put(ENTITY_API_URL_ID, phone.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phone)))
            .andExpect(status().isBadRequest());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(phone))
            )
            .andExpect(status().isBadRequest());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(phone)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePhoneWithPatch() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phone using partial update
        Phone partialUpdatedPhone = new Phone();
        partialUpdatedPhone.setId(phone.getId());

        restPhoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPhone.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPhone))
            )
            .andExpect(status().isOk());

        // Validate the Phone in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPhoneUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPhone, phone), getPersistedPhone(phone));
    }

    @Test
    @Transactional
    void fullUpdatePhoneWithPatch() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the phone using partial update
        Phone partialUpdatedPhone = new Phone();
        partialUpdatedPhone.setId(phone.getId());

        partialUpdatedPhone.phone(UPDATED_PHONE);

        restPhoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPhone.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPhone))
            )
            .andExpect(status().isOk());

        // Validate the Phone in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPhoneUpdatableFieldsEquals(partialUpdatedPhone, getPersistedPhone(partialUpdatedPhone));
    }

    @Test
    @Transactional
    void patchNonExistingPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, phone.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(phone))
            )
            .andExpect(status().isBadRequest());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(phone))
            )
            .andExpect(status().isBadRequest());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPhone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        phone.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPhoneMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(phone)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Phone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePhone() throws Exception {
        // Initialize the database
        insertedPhone = phoneRepository.saveAndFlush(phone);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the phone
        restPhoneMockMvc
            .perform(delete(ENTITY_API_URL_ID, phone.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return phoneRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Phone getPersistedPhone(Phone phone) {
        return phoneRepository.findById(phone.getId()).orElseThrow();
    }

    protected void assertPersistedPhoneToMatchAllProperties(Phone expectedPhone) {
        assertPhoneAllPropertiesEquals(expectedPhone, getPersistedPhone(expectedPhone));
    }

    protected void assertPersistedPhoneToMatchUpdatableProperties(Phone expectedPhone) {
        assertPhoneAllUpdatablePropertiesEquals(expectedPhone, getPersistedPhone(expectedPhone));
    }
}
