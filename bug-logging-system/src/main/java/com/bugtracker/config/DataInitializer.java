package com.bugtracker.config;

import com.bugtracker.model.Bug;
import com.bugtracker.model.BugPriority;
import com.bugtracker.model.BugStatus;
import com.bugtracker.model.User;
import com.bugtracker.repository.BugRepository;
import com.bugtracker.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      BugRepository bugRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("admin", passwordEncoder.encode("admin123"),
                        "ADMIN", "Admin User"));
                userRepository.save(new User("tester", passwordEncoder.encode("tester123"),
                        "TESTER", "Test User"));
                userRepository.save(new User("developer", passwordEncoder.encode("dev123"),
                        "DEVELOPER", "Developer User"));
            }

            if (bugRepository.count() == 0) {
                Bug bug1 = new Bug();
                bug1.setTitle("Login page crashes on mobile Safari");
                bug1.setDescription("When accessing the login page on iOS Safari 17, the page fails to render the form fields. Console shows a JavaScript TypeError related to the form validation script.");
                bug1.setPriority(BugPriority.CRITICAL);
                bug1.setStatus(BugStatus.NEW);
                bug1.setReportedBy("tester");
                bugRepository.save(bug1);

                Bug bug2 = new Bug();
                bug2.setTitle("Dashboard charts not loading for large datasets");
                bug2.setDescription("When the dataset exceeds 10,000 records, the dashboard analytics charts fail to render. The loading spinner runs indefinitely. No errors in console but network tab shows a 504 timeout.");
                bug2.setPriority(BugPriority.HIGH);
                bug2.setStatus(BugStatus.ASSIGNED);
                bug2.setReportedBy("admin");
                bug2.setAssignedTo("developer");
                bugRepository.save(bug2);

                Bug bug3 = new Bug();
                bug3.setTitle("Email notifications sent with wrong timezone");
                bug3.setDescription("All email notifications display timestamps in UTC instead of the user's configured timezone. Affects daily digest emails and bug update notifications.");
                bug3.setPriority(BugPriority.MEDIUM);
                bug3.setStatus(BugStatus.IN_PROGRESS);
                bug3.setReportedBy("tester");
                bug3.setAssignedTo("developer");
                bugRepository.save(bug3);

                Bug bug4 = new Bug();
                bug4.setTitle("Export to CSV generates corrupted file");
                bug4.setDescription("Clicking 'Export to CSV' on the bug list page generates a file with malformed headers. Special characters in bug titles cause the CSV columns to shift.");
                bug4.setPriority(BugPriority.HIGH);
                bug4.setStatus(BugStatus.FIXED);
                bug4.setReportedBy("admin");
                bug4.setAssignedTo("developer");
                bug4.setResolution("Fixed CSV encoding to use UTF-8 BOM and proper escaping for special characters in all fields.");
                bugRepository.save(bug4);

                Bug bug5 = new Bug();
                bug5.setTitle("Search filter ignores case sensitivity setting");
                bug5.setDescription("The search filter on the bug list has a 'case sensitive' toggle, but toggling it has no effect. All searches are always case-insensitive regardless of the setting.");
                bug5.setPriority(BugPriority.LOW);
                bug5.setStatus(BugStatus.VERIFIED);
                bug5.setReportedBy("tester");
                bug5.setAssignedTo("developer");
                bug5.setResolution("Updated the search query builder to respect the caseSensitive parameter when constructing the SQL WHERE clause.");
                bugRepository.save(bug5);

                Bug bug6 = new Bug();
                bug6.setTitle("Password reset link expires too quickly");
                bug6.setDescription("Password reset tokens expire after 5 minutes. Users report that by the time they check their email and click the link, it has already expired. Industry standard is 1 hour.");
                bug6.setPriority(BugPriority.MEDIUM);
                bug6.setStatus(BugStatus.CLOSED);
                bug6.setReportedBy("admin");
                bug6.setAssignedTo("developer");
                bug6.setResolution("Extended token expiry from 5 minutes to 60 minutes. Also added a configuration property to make this adjustable.");
                bugRepository.save(bug6);

                Bug bug7 = new Bug();
                bug7.setTitle("File upload size limit not enforced on API endpoint");
                bug7.setDescription("The REST API endpoint /api/attachments accepts files larger than the 10MB limit configured in the UI. Only the frontend validates file size; the backend has no size check.");
                bug7.setPriority(BugPriority.CRITICAL);
                bug7.setStatus(BugStatus.REOPENED);
                bug7.setReportedBy("tester");
                bug7.setAssignedTo("developer");
                bug7.setResolution("Previous fix only added a check on content-length header, which can be spoofed. Need to add streaming size validation.");
                bugRepository.save(bug7);

                Bug bug8 = new Bug();
                bug8.setTitle("Pagination breaks when filtering by multiple tags");
                bug8.setDescription("Applying two or more tag filters on the bug list causes the pagination to show incorrect page counts and some bugs appear on multiple pages.");
                bug8.setPriority(BugPriority.MEDIUM);
                bug8.setStatus(BugStatus.NEW);
                bug8.setReportedBy("tester");
                bugRepository.save(bug8);

                Bug bug9 = new Bug();
                bug9.setTitle("Dark mode toggle does not persist across sessions");
                bug9.setDescription("Switching to dark mode works correctly within a session, but after logging out and logging back in, the theme resets to light mode. The preference should be saved to the user profile.");
                bug9.setPriority(BugPriority.LOW);
                bug9.setStatus(BugStatus.ASSIGNED);
                bug9.setReportedBy("admin");
                bug9.setAssignedTo("tester");
                bugRepository.save(bug9);

                Bug bug10 = new Bug();
                bug10.setTitle("Concurrent bug edits cause data loss");
                bug10.setDescription("When two users edit the same bug simultaneously, the last save overwrites the first without any conflict detection or warning. This has caused resolution notes to be lost.");
                bug10.setPriority(BugPriority.CRITICAL);
                bug10.setStatus(BugStatus.IN_PROGRESS);
                bug10.setReportedBy("admin");
                bug10.setAssignedTo("developer");
                bugRepository.save(bug10);
            }
        };
    }
}
