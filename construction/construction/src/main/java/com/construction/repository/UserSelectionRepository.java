package com.construction.repository;

import com.construction.model.UserSelection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSelectionRepository extends JpaRepository<UserSelection, Long> {
    List<UserSelection> findByUserUserId(Long userId);
    List<UserSelection> findByStatus(String status);
    List<UserSelection> findByAdminVerified(Boolean verified);
}