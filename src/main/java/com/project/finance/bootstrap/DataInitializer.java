package com.project.finance.bootstrap; // Adjust this package name if your structure is different

import com.project.finance.model.FinancialRecord;
import com.project.finance.model.Role;
import com.project.finance.model.TransactionType;
import com.project.finance.model.User;
import com.project.finance.repository.FinancialRecordRepository;
import com.project.finance.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;


    public DataInitializer(UserRepository userRepository,
                           FinancialRecordRepository recordRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        // Only insert data if the users table is completely empty
        if (userRepository.count() == 0) {
            System.out.println(" Database is empty. Seeding initial data...");

            // Create Users
            User admin = new User("admin@zorvyn.com", passwordEncoder.encode("admin123"), Role.ADMIN);
            admin.setActive(true);

            User analyst = new User("analyst@zorvyn.com", passwordEncoder.encode("analyst123"), Role.ANALYST);
            analyst.setActive(true);

            User viewer = new User("viewer@zorvyn.com", passwordEncoder.encode("viewer123"), Role.VIEWER);
            viewer.setActive(true);

            // Save users to the database (Reassigning to capture the generated IDs)
            admin = userRepository.save(admin);
            analyst = userRepository.save(analyst);
            viewer = userRepository.save(viewer);


            //  Financial Records

            // Record 1 (Analyst - Income)
            FinancialRecord record1 = new FinancialRecord();
            record1.setAmount(new BigDecimal("5000.00"));
            record1.setType(TransactionType.INCOME);
            record1.setCategory("Salary");
            record1.setTransactionDate(LocalDate.now().minusDays(10));
            record1.setNotes("Monthly Analyst Salary");
            record1.setUser(analyst);

            // Record 2 (Analyst - Expense)
            FinancialRecord record2 = new FinancialRecord();
            record2.setAmount(new BigDecimal("150.00"));
            record2.setType(TransactionType.EXPENSE);
            record2.setCategory("Food");
            record2.setTransactionDate(LocalDate.now().minusDays(5));
            record2.setNotes("Team Lunch at Starbucks");
            record2.setUser(analyst);

            // Record 3 (Analyst - Expense)
            FinancialRecord record3 = new FinancialRecord();
            record3.setAmount(new BigDecimal("1200.00"));
            record3.setType(TransactionType.EXPENSE);
            record3.setCategory("Travel");
            record3.setTransactionDate(LocalDate.now().minusDays(2));
            record3.setNotes("Client Visit Flight Tickets");
            record3.setUser(analyst);

            // Record 4 (Admin - Income)
            FinancialRecord record4 = new FinancialRecord();
            record4.setAmount(new BigDecimal("8500.00"));
            record4.setType(TransactionType.INCOME);
            record4.setCategory("Salary");
            record4.setTransactionDate(LocalDate.now().minusDays(10));
            record4.setNotes("Monthly Admin Salary");
            record4.setUser(admin);

            // Record 5 (Admin - Expense)
            FinancialRecord record5 = new FinancialRecord();
            record5.setAmount(new BigDecimal("80.50"));
            record5.setType(TransactionType.EXPENSE);
            record5.setCategory("Shopping");
            record5.setTransactionDate(LocalDate.now().minusDays(1));
            record5.setNotes("Office Supplies");
            record5.setUser(admin);

            // Record 6 (Viewer - Expense)
            FinancialRecord record6 = new FinancialRecord();
            record6.setAmount(new BigDecimal("45.00"));
            record6.setType(TransactionType.EXPENSE);
            record6.setCategory("Food");
            record6.setTransactionDate(LocalDate.now());
            record6.setNotes("Snacks and Coffee");
            record6.setUser(viewer);

            recordRepository.saveAll(Arrays.asList(record1, record2, record3, record4, record5, record6));

            System.out.println("Sample Data Initialized Successfully!");
        } else {
            System.out.println("⚡ Database already contains data. Skipping initialization.");
        }
    }
}