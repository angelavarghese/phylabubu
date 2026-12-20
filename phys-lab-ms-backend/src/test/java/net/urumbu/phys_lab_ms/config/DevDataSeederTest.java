package net.urumbu.phys_lab_ms.config;

import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.ComplaintRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentListRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("dev")
class DevDataSeederTest {

    @Autowired
    private DevDataSeeder seeder;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ExperimentListRepository experimentListRepository;
    @Autowired
    private AttendanceSessionRepository attendanceSessionRepository;
    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;
    @Autowired
    private ExperimentRecordRepository experimentRecordRepository;
    @Autowired
    private ComplaintRepository complaintRepository;

    @Test
    void loadsDemoDatasetAndSkipsWhenRunAgain() throws Exception {
        assertCounts();

        seeder.run();

        assertCounts();
    }

    private void assertCounts() {
        assertAll(
                () -> assertEquals(3, teacherRepository.count()),
                () -> assertEquals(3, staffRepository.count()),
                () -> assertEquals(3, batchRepository.count()),
                () -> assertEquals(9, studentRepository.count()),
                () -> assertEquals(6, experimentListRepository.count()),
                () -> assertEquals(4, attendanceSessionRepository.count()),
                () -> assertEquals(12, attendanceRecordRepository.count()),
                () -> assertEquals(6, experimentRecordRepository.count()),
                () -> assertEquals(3, complaintRepository.count()));
    }
}
