package com.example.ArtManagementMvc.controller;

import com.example.ArtManagementMvc.dto.ArtForm;
import com.example.ArtManagementMvc.dto.TransactionForm;
import com.example.ArtManagementMvc.exception.DuplicateObjectException;
import com.example.ArtManagementMvc.exception.InvalidTransOperationException;
import com.example.ArtManagementMvc.exception.InvalidTransactionException;
import com.example.ArtManagementMvc.model.Art;
import com.example.ArtManagementMvc.model.Customer;
import com.example.ArtManagementMvc.model.Transaction;
import com.example.ArtManagementMvc.service.ArtService;
import com.example.ArtManagementMvc.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/transactions")
public class TransactionController {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(TransactionController.class);

    private final TransactionService transactionService;
    private final ArtService artService;

    public TransactionController(TransactionService transactionService, ArtService artService) {
        this.transactionService = transactionService;
        this.artService = artService;
    }

    // READ: View all transactions
    @GetMapping
    public String viewTransactions(Model model) {
        model.addAttribute("transactions", transactionService.findAllTransactions());
        return "Transactions";
    }

    // READ: View details of a specific transaction
    @GetMapping("/{id}")
    public String viewTransactionDetail(@PathVariable int id, Model model) {
        Transaction existing = transactionService.findTransactionById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid transaction ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                });

        TransactionForm form = mapEntityToForm(existing);
        model.addAttribute("transaction", form);
        return "TransactionDetail";
    }

    // CREATE: Show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        TransactionForm form = new TransactionForm();
        form.setCustomer(new Customer());
        model.addAttribute("transaction", form);
        List<Art> availableArts = artService.findAllArts().stream().filter(Art::isAvailable).collect(Collectors.toList());
        model.addAttribute("availableArts", availableArts);
        return "TransactionAdd";
    }

    // CREATE: Process add form
    @PostMapping("/add")
    public String addTransaction(@Valid @ModelAttribute("transaction") TransactionForm form,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionAdd";
        }

        try {
            Transaction transaction = new Transaction();

            String rawNumber = form.getTransactionId().trim().toUpperCase();
            String formattedNumber = rawNumber.startsWith("TXN-") ? rawNumber : "TXN-" + rawNumber;
            transaction.setTransactionId(formattedNumber);

            transaction.setCustomer(form.getCustomer());
            transaction.setTransactionDate(form.getTransactionDate());
            transaction.setTransactionPrice(form.getTransactionPrice());

            List<Art> selectedArts = resolveSelectedArts(form.getSelectedArtIds());
            transaction.setArtPieces(selectedArts);

            transactionService.addTransaction(transaction);

        } catch (IllegalArgumentException | InvalidTransactionException | InvalidTransOperationException e) {
            logger.error("Transaction error: ", e);
            model.addAttribute("errorMessage", "Transaction error: " + e.getMessage());
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionAdd";
        } catch (DuplicateObjectException e) {
            logger.error("Duplicate transaction error: ", e);
            model.addAttribute("errorMessage", "Duplicate transaction error: " + e.getMessage());
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionAdd";
        } catch (Exception e) {
            String error = "saveTransaction Error: ";
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while saving the transaction.");
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionAdd";
        }

        return "redirect:/transactions";
    }

    // UPDATE: Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        Transaction existing = transactionService.findTransactionById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid transaction ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                });

        TransactionForm form = mapEntityToForm(existing);
        model.addAttribute("transaction", form);
        model.addAttribute("availableArts", artService.findAllArts());
        return "TransactionEdit";
    }

    // UPDATE: Process edit form
    @PostMapping("/edit/{id}")
    public String editTransaction(@PathVariable int id,
                                  @Valid @ModelAttribute("transaction") TransactionForm form,
                                  BindingResult bindingResult,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionEdit";
        }

        try {
            Transaction existing = transactionService.findTransactionById(id)
                    .orElseThrow(() -> {
                        IllegalArgumentException ex = new IllegalArgumentException(
                                "Invalid transaction ID: " + id
                        );
                        logger.error(ex.getMessage(), ex);
                        return ex;
                    });

            existing.setId(form.getId());
            existing.setTransactionId(form.getTransactionId().trim().toUpperCase());
            existing.setCustomer(form.getCustomer());
            existing.setTransactionDate(form.getTransactionDate());
            existing.setTransactionPrice(form.getTransactionPrice());

            List<Art> selectedArts = resolveSelectedArts(form.getSelectedArtIds());
            existing.setArtPieces(selectedArts);

            transactionService.updateTransaction(existing);

        } catch (IllegalArgumentException | InvalidTransactionException | InvalidTransOperationException e) {
            logger.error("Transaction error: ", e);
            model.addAttribute("errorMessage", "Transaction error: " + e.getMessage());
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionEdit";
        } catch (DuplicateObjectException e) {
            logger.error("Duplicate transaction error: ", e);
            model.addAttribute("errorMessage", "Duplicate transaction error: " + e.getMessage());
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionEdit";
        } catch (Exception e) {
            String error = "updateTransaction Error: ";
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while updating the transaction.");
            model.addAttribute("availableArts", artService.findAllArts());
            return "TransactionEdit";
        }

        return "redirect:/transactions";
    }

    // DELETE: Remove a transaction
    @GetMapping("/delete/{id}")
    public String deleteTransaction(@PathVariable int id, Model model) {
        try {
            transactionService.deleteTransaction(id);
        } catch (Exception e) {
            String error = "deleteTransaction Error: ";
            logger.error(error, e);
            model.addAttribute("errorMessage", "An unexpected error occurred while deleting the transaction.");
            model.addAttribute("transactions", transactionService.findAllTransactions());
            return "Transactions";
        }

        return "redirect:/transactions";
    }

    // Helper: Convert selected Art IDs into managed Art entities
    private List<Art> resolveSelectedArts(List<Integer> selectedArtIds) {
        List<Art> arts = new ArrayList<>();
        if (selectedArtIds != null) {
            for (Integer artId : selectedArtIds) {
                artService.findArtById(artId).ifPresent(arts::add);
            }
        }
        return arts;
    }

    // Helper: Map Transaction Entity to TransactionForm DTO
    private TransactionForm mapEntityToForm(Transaction existing) {
        TransactionForm form = new TransactionForm();
        form.setId(existing.getId());
        form.setTransactionId(existing.getTransactionId());
        form.setCustomer(existing.getCustomer() != null ? existing.getCustomer() : new Customer());
        if (existing.getTransactionDate() != null) {
            form.setTransactionDate(existing.getTransactionDate());
        }
        if (existing.getTransactionPrice() != null) {
            form.setTransactionPrice(existing.getTransactionPrice());
        }

        List<ArtForm> artForms = new ArrayList<>();
        List<Integer> selectedIds = new ArrayList<>();
        if (existing.getArtPieces() != null) {
            for (Art art : existing.getArtPieces()) {
                selectedIds.add(art.getId());
                ArtForm af = new ArtForm();
                af.setId(art.getId());
                af.setArtId(art.getArtId());
                af.setArtType(art.getArtType());
                af.setTitle(art.getTitle());
                af.setAuthorName(art.getAuthorName());
                af.setPrice(art.getPrice());
                af.setAvailable(art.isAvailable());
                artForms.add(af);
            }
        }
        form.setArtPieces(artForms);
        form.setSelectedArtIds(selectedIds);
        return form;
    }
}