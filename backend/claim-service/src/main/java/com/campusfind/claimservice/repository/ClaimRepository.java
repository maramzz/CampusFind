package com.campusfind.claimservice.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.campusfind.claimservice.models.Claim;

public interface ClaimRepository extends MongoRepository<Claim, String> {

    List<Claim> findByItemId(Long itemId);

    List<Claim> findByStudentEmail(String studentEmail);
}
