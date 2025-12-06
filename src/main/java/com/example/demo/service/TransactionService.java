package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class TransactionService {

    @Autowired private TransactionRepository repository;
    @Autowired private UserRepository userRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // --- REGEX PATTERNS ---
    // BD Phone: Optional +88 or 88, then 01, then 3-9, then 8 digits. Total 11 digits approx.
    private static final Pattern BD_PHONE_PATTERN = Pattern.compile("^(?:\\+88|88)?(01[3-9]\\d{8})$");

    // Name/Text: Only Letters and Spaces. No numbers or special symbols allowed.
    private static final Pattern TEXT_ONLY_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");

    // --- User & Setup ---
    public void registerUser(User user) {
        String cleanPassword = user.getPassword().trim();
        user.setPassword(passwordEncoder.encode(cleanPassword));
        userRepository.save(user);
    }
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
    public void updateGoal(double goalAmount, User user) {
        user.setMonthlyGoal(goalAmount);
        userRepository.save(user);
    }

    // --- Transactions ---
    public List<Transaction> getTransactionsByUser(User user, String filter) {
        LocalDate now = LocalDate.now();
        if ("month".equals(filter)) {
            return repository.findAllByUserAndDateBetweenOrderByDateDesc(user, now.withDayOfMonth(1), now);
        } else if ("year".equals(filter)) {
            return repository.findAllByUserAndDateBetweenOrderByDateDesc(user, now.withDayOfYear(1), now);
        }
        return repository.findAllByUserOrderByDateDesc(user);
    }

    public double calculateNetBalance(User user) {
        double balance = 0;
        for (Transaction t : repository.findAllByUserOrderByDateDesc(user)) {
            balance = t.applyImpact(balance);
        }
        return balance;
    }

    // --- VALIDATION HELPER ---
    private String validateCommonInputs(double amount, String text) {
        if (amount <= 0) {
            return "ERROR: Amount must be a positive number greater than 0.";
        }
        if (!TEXT_ONLY_PATTERN.matcher(text).matches()) {
            return "ERROR: '" + text + "' is invalid. Use alphabets only (no numbers/symbols).";
        }
        return "VALID";
    }

    // --- SMART LOGIC: Auto-Correct ---
    private void autoCorrectIncome(Income t) {
        String desc = t.getDescription().toLowerCase();
        if (desc.contains("medicine") || desc.contains("pharmacy") || desc.contains("drug") || desc.contains("sales") || desc.contains("shop")) t.setCategory("Business");
        else if (desc.contains("salary") || desc.contains("wage") || desc.contains("stipend")) t.setCategory("Salary");
        else if (desc.contains("rent") || desc.contains("tenant")) t.setCategory("Rental");
        else if (desc.contains("project") || desc.contains("client") || desc.contains("freelance")) t.setCategory("Freelance");
    }

    private void autoCorrectExpense(Expense t) {
        String desc = t.getDescription().toLowerCase();
        if (desc.contains("medicine") || desc.contains("doctor") || desc.contains("pharmacy")) t.setCategory("Health");
        else if (desc.contains("rickshaw") || desc.contains("bus") || desc.contains("uber")) t.setCategory("Transport");
        else if (desc.contains("burger") || desc.contains("pizza") || desc.contains("rice") || desc.contains("lunch")) t.setCategory("Food");
        else if (desc.contains("shirt") || desc.contains("pant") || desc.contains("shoe")) t.setCategory("Shopping");
    }

    // --- SAVE METHODS WITH VALIDATION ---

    public String saveIncome(Income income, User user) {
        // Validate
        String validation = validateCommonInputs(income.getAmount(), income.getDescription());
        if (!validation.equals("VALID")) return validation;

        autoCorrectIncome(income);
        income.setDate(LocalDate.now());
        income.setUser(user);
        repository.save(income);
        return "SUCCESS";
    }

    public String saveExpense(Expense expense, User user) {
        // Validate
        String validation = validateCommonInputs(expense.getAmount(), expense.getDescription());
        if (!validation.equals("VALID")) return validation;

        double balance = calculateNetBalance(user);
        if (expense.getAmount() > balance) {
            return "ERROR: Insufficient Balance! You cannot spend more than you have.";
        }

        autoCorrectExpense(expense);
        expense.setDate(LocalDate.now());
        expense.setUser(user);
        repository.save(expense);

        if (expense.getAmount() > (balance * 0.5)) {
            return "WARNING: That purchase was over 50% of your remaining balance!";
        }
        return "SUCCESS";
    }

    public String saveLoan(Loan loan, User user) {
        // 1. Validate Amount
        if (loan.getAmount() <= 0) return "ERROR: Amount must be positive.";

        // 2. Validate Name (Text Only)
        if (!TEXT_ONLY_PATTERN.matcher(loan.getPersonName()).matches()) {
            return "ERROR: Name '" + loan.getPersonName() + "' contains invalid characters. Use letters only.";
        }

        // 3. Validate BD Phone Number
        if (!BD_PHONE_PATTERN.matcher(loan.getPhoneNumber()).matches()) {
            return "ERROR: Invalid Phone Number. Enter a valid Bangladeshi number (e.g., 017...)";
        }

        // 4. Duplicate Check
        Loan existingOwner = loanRepository.findFirstByPhoneNumberAndUser(loan.getPhoneNumber(), user);
        if (existingOwner != null) {
            if (!existingOwner.getPersonName().equalsIgnoreCase(loan.getPersonName())) {
                return "ERROR: This number is already assigned to " + existingOwner.getPersonName();
            }
        }

        loan.setUser(user);
        loanRepository.save(loan);
        return "SUCCESS";
    }

    public void updateTransaction(Long id, double amount, String description, String category, User user) {
        Transaction t = repository.findByIdAndUser(id, user);
        if (t != null) {
            t.setAmount(amount);
            t.setDescription(description);
            if(category.equals(t.getCategory())) {
                if (t instanceof Income) autoCorrectIncome((Income) t);
                else autoCorrectExpense((Expense) t);
            } else {
                t.setCategory(category);
            }
            repository.save(t);
        }
    }

    // ... inside TransactionService class ...

    // UPDATED: Now returns String (Message) instead of void
    public String updateLoan(Long id, String personName, String phoneNumber, double amount, String type, User user) {

        // 1. Validate Amount
        if (amount <= 0) return "ERROR: Amount must be positive.";

        // 2. Validate Name (Text Only)
        if (!TEXT_ONLY_PATTERN.matcher(personName).matches()) {
            return "ERROR: Name '" + personName + "' is invalid. Use letters only.";
        }

        // 3. Validate BD Phone Number
        if (!BD_PHONE_PATTERN.matcher(phoneNumber).matches()) {
            return "ERROR: Invalid Phone Number. Enter a valid Bangladeshi number (e.g., 017...)";
        }

        Loan loan = loanRepository.findByIdAndUser(id, user);
        if(loan != null) {
            // 4. Duplicate Check (If changing number/name, make sure it doesn't conflict)
            // We skip this check if the number hasn't changed
            if (!loan.getPhoneNumber().equals(phoneNumber)) {
                Loan existingOwner = loanRepository.findFirstByPhoneNumberAndUser(phoneNumber, user);
                if (existingOwner != null && !existingOwner.getPersonName().equalsIgnoreCase(personName)) {
                    return "ERROR: This number is already assigned to " + existingOwner.getPersonName();
                }
            }

            // All Good - Update
            loan.setPersonName(personName);
            loan.setPhoneNumber(phoneNumber);
            loan.setAmount(amount);
            loan.setType(type);
            loanRepository.save(loan);
            return "SUCCESS";
        }
        return "ERROR: Loan not found.";
    }

    // ... rest of delete/find methods ...
    public List<Loan> getLoansByUser(User user) { return loanRepository.findAllByUser(user); }
    public void deleteLoan(Long id) { loanRepository.deleteById(id); }
}