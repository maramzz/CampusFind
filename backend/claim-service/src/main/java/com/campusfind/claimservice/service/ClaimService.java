package com.campusfind.claimservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.campusfind.claimservice.client.ItemClient;
import com.campusfind.claimservice.dto.ItemResponse;
import com.campusfind.claimservice.exceptions.ClaimNotFoundException;
import com.campusfind.claimservice.exceptions.ItemNotFoundException;
import com.campusfind.claimservice.models.Claim;
import com.campusfind.claimservice.models.ClaimStatus;
import com.campusfind.claimservice.repository.ClaimRepository;

import feign.FeignException;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemClient itemClient;

    public ClaimService(ClaimRepository claimRepository, ItemClient itemClient) {
        this.claimRepository = claimRepository;
        this.itemClient = itemClient;
    }

    // Create a claim only if the referenced item exists in Item Service.
    public Claim createClaim(Claim claim) {
        try {
            ItemResponse item = itemClient.getItemById(claim.getItemId());

            if (item == null || item.getId() == null) {
                throw new ItemNotFoundException(claim.getItemId());
            }
        } catch (FeignException.NotFound ex) {
            throw new ItemNotFoundException(claim.getItemId());
        }

        claim.setId(null); // Let MongoDB generate a new ObjectId.
        claim.setStatus(ClaimStatus.PENDING);
        claim.setDateSubmitted(LocalDateTime.now());

        return claimRepository.save(claim);
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public Claim getClaimById(String id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ClaimNotFoundException(id));
    }

    public List<Claim> getClaimsByItemId(Long itemId) {
        return claimRepository.findByItemId(itemId);
    }

    public List<Claim> getClaimsByStudentEmail(String email) {
        return claimRepository.findByStudentEmail(email);
    }

    public Claim updateClaimStatus(String id, ClaimStatus status) {
        Claim claim = getClaimById(id);
        claim.setStatus(status);
        return claimRepository.save(claim);
    }

    public void deleteClaim(String id) {
        Claim claim = getClaimById(id);
        claimRepository.delete(claim);
    }
}
