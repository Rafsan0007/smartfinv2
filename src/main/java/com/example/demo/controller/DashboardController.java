package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.PdfService;
import com.example.demo.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired private TransactionService service;
    @Autowired private PdfService pdfService;

    // Login/Register
    @GetMapping("/login") public String loginPage() { return "login"; }
    @GetMapping("/register") public String registerPage(Model model) { model.addAttribute("user", new User()); return "register"; }
    @PostMapping("/saveUser") public String saveUser(@ModelAttribute User user) { service.registerUser(user); return "redirect:/login?success"; }

    @GetMapping("/")
    public String viewDashboard(Model model, Principal principal, @RequestParam(required = false) String filter) {
        User user = service.findByUsername(principal.getName());
        double balance = service.calculateNetBalance(user);

        double progress = 0;
        if (user.getMonthlyGoal() > 0) {
            progress = (balance / user.getMonthlyGoal()) * 100;
            if (progress > 100) progress = 100;
        }

        List<Loan> allLoans = service.getLoansByUser(user);
        List<Loan> myDebts = allLoans.stream().filter(l -> l.getType().equals("PAYABLE")).collect(Collectors.toList());
        List<Loan> peopleDebts = allLoans.stream().filter(l -> l.getType().equals("RECEIVABLE")).collect(Collectors.toList());

        model.addAttribute("transactions", service.getTransactionsByUser(user, filter));
        model.addAttribute("currentFilter", filter);
        model.addAttribute("myDebts", myDebts);
        model.addAttribute("peopleDebts", peopleDebts);
        model.addAttribute("balance", balance);
        model.addAttribute("user", user);
        model.addAttribute("goalProgress", (int) progress);

        model.addAttribute("newIncome", new Income());
        model.addAttribute("newExpense", new Expense());
        model.addAttribute("newLoan", new Loan());
        return "index";
    }

    // ... inside DashboardController class ...

    @PostMapping("/addIncome")
    public String addIncome(@ModelAttribute Income income, Principal principal, RedirectAttributes redirectAttributes) {
        User user = service.findByUsername(principal.getName());
        String result = service.saveIncome(income, user);

        if (result.startsWith("ERROR")) {
            redirectAttributes.addFlashAttribute("error", result);
        }
        return "redirect:/";
    }

    @PostMapping("/addExpense")
    public String addExpense(@ModelAttribute Expense expense, Principal principal, RedirectAttributes redirectAttributes) {
        User user = service.findByUsername(principal.getName());
        String result = service.saveExpense(expense, user);

        if (result.startsWith("ERROR")) {
            redirectAttributes.addFlashAttribute("error", result);
        } else if (result.startsWith("WARNING")) {
            redirectAttributes.addFlashAttribute("warning", result);
        }
        return "redirect:/";
    }

    @PostMapping("/addLoan")
    public String addLoan(@ModelAttribute Loan loan, Principal principal, RedirectAttributes redirectAttributes) {
        String result = service.saveLoan(loan, service.findByUsername(principal.getName()));
        if(result.startsWith("ERROR")) {
            redirectAttributes.addFlashAttribute("error", result);
        }
        return "redirect:/";
    }


    @PostMapping("/updateLoan")
    public String updateLoan(@RequestParam Long id,
                             @RequestParam String personName,
                             @RequestParam String phoneNumber,
                             @RequestParam double amount,
                             @RequestParam String type,
                             Principal principal,
                             RedirectAttributes redirectAttributes) { // Added RedirectAttributes

        User user = service.findByUsername(principal.getName());

        String result = service.updateLoan(id, personName, phoneNumber, amount, type, user);

        // Capture Error if validation failed
        if (result.startsWith("ERROR")) {
            redirectAttributes.addFlashAttribute("error", result);
        }

        return "redirect:/";
    }

    @GetMapping("/deleteLoan/{id}")
    public String deleteLoan(@PathVariable Long id) {
        service.deleteLoan(id);
        return "redirect:/";
    }

    @PostMapping("/setGoal")
    public String setGoal(@RequestParam double goalAmount, Principal principal) {
        service.updateGoal(goalAmount, service.findByUsername(principal.getName()));
        return "redirect:/";
    }

    @PostMapping("/updateTransaction")
    public String updateTransaction(@RequestParam Long id, @RequestParam double amount,
                                    @RequestParam String description, @RequestParam String category, Principal principal) {
        service.updateTransaction(id, amount, description, category, service.findByUsername(principal.getName()));
        return "redirect:/";
    }

    @GetMapping("/export-pdf")
    public void exportPdf(Principal principal, HttpServletResponse response) throws IOException {
        User user = service.findByUsername(principal.getName());
        List<Transaction> transactions = service.getTransactionsByUser(user, null);
        byte[] pdfBytes = pdfService.generateTransactionReport(transactions, user.getUsername());
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=SmartFin_Report.pdf");
        response.getOutputStream().write(pdfBytes);
    }
}