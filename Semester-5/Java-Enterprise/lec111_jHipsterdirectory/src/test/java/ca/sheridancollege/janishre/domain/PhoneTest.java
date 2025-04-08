package ca.sheridancollege.janishre.domain;

import static ca.sheridancollege.janishre.domain.PhoneTestSamples.*;
import static ca.sheridancollege.janishre.domain.StudentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ca.sheridancollege.janishre.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PhoneTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Phone.class);
        Phone phone1 = getPhoneSample1();
        Phone phone2 = new Phone();
        assertThat(phone1).isNotEqualTo(phone2);

        phone2.setId(phone1.getId());
        assertThat(phone1).isEqualTo(phone2);

        phone2 = getPhoneSample2();
        assertThat(phone1).isNotEqualTo(phone2);
    }

    @Test
    void studentTest() {
        Phone phone = getPhoneRandomSampleGenerator();
        Student studentBack = getStudentRandomSampleGenerator();

        phone.setStudent(studentBack);
        assertThat(phone.getStudent()).isEqualTo(studentBack);

        phone.student(null);
        assertThat(phone.getStudent()).isNull();
    }
}
