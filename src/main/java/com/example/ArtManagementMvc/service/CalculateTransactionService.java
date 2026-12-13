
package com.example.ArtManagementMvc.service;

import com.example.ArtManagementMvc.exception.*;
import com.example.ArtManagementMvc.model.*;
import com.example.ArtManagementMvc.repository.*;
import org.springframework.stereotype.Service;

@Service
public class CalculateTransactionService {

    public double calculateTransactionPrice(Transaction transaction) {
        double total = 0.0;
        for (Art art : transaction.getArtPieces()) {
            total += art.getPrice();
            total += 10.99; // Basic shipping cost per piece[cite: 1]

            if (art instanceof Sculpture) {
                total += ((Sculpture) art).getWeightOunces() * 0.20; // Sculpture additional cost[cite: 1]
            } else if (art instanceof Painting) {
                Painting p = (Painting) art;
                double area = p.getHeightInches() * p.getWidthInches();
                if (area < 100) {
                    total += 5.99; // Less than 100 sq inches[cite: 1]
                } else if (area <= 300) {
                    total += 10.99; // Between 100 and 300 sq inches[cite: 1]
                } else {
                    total += 15.99; // Above 300 sq inches[cite: 1]
                }
            }
        }
        return total;
    }

}

