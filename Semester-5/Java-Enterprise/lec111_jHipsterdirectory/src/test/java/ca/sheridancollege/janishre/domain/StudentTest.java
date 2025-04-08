package ca.sheridancollege.janishre.domain;

import static ca.sheridancollege.janishre.domain.AddressTestSamples.*;
import static ca.sheridancollege.janishre.domain.PhoneTestSamples.*;
import static ca.sheridancollege.janishre.domain.StudentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ca.sheridancollege.janishre.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StudentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Student.class);
        Student student1 = getStudentSample1();
        Student student2 = new Student();
        assertThat(student1).isNotEqualTo(student2);

        student2.setId(student1.getId());
        assertThat(student1).isEqualTo(student2);

        student2 = getStudentSample2();
        assertThat(student1).isNotEqualTo(student2);
    }

    @Test
    void addressTest() {
        Student student = getStudentRandomSampleGenerator();
        Address addressBack = getAddressRandomSampleGenerator();

        student.addAddress(addressBack);
        assertThat(student.getAddresses()).containsOnly(addressBack);
        assertThat(addressBack.getStudent()).isEqualTo(student);

        student.removeAddress(addressBack);
        assertThat(student.getAddresses()).doesNotContain(addressBack);
        assertThat(addressBack.getStudent()).isNull();

        student.addresses(new HashSet<>(Set.of(addressBack)));
        assertThat(student.getAddresses()).containsOnly(addressBack);
        assertThat(addressBack.getStudent()).isEqualTo(student);

        student.setAddresses(new HashSet<>());
        assertThat(student.getAddresses()).doesNotContain(addressBack);
        assertThat(addressBack.getStudent()).isNull();
    }

    @Test
    void phoneTest() {
        Student student = getStudentRandomSampleGenerator();
        Phone phoneBack = getPhoneRandomSampleGenerator();

        student.addPhone(phoneBack);
        assertThat(student.getPhones()).containsOnly(phoneBack);
        assertThat(phoneBack.getStudent()).isEqualTo(student);

        student.removePhone(phoneBack);
        assertThat(student.getPhones()).doesNotContain(phoneBack);
        assertThat(phoneBack.getStudent()).isNull();

        student.phones(new HashSet<>(Set.of(phoneBack)));
        assertThat(student.getPhones()).containsOnly(phoneBack);
        assertThat(phoneBack.getStudent()).isEqualTo(student);

        student.setPhones(new HashSet<>());
        assertThat(student.getPhones()).doesNotContain(phoneBack);
        assertThat(phoneBack.getStudent()).isNull();
    }
}
