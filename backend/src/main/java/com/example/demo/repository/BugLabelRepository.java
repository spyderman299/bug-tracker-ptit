package com.example.demo.repository;

import com.example.demo.entity.BugLabel;
import com.example.demo.entity.BugLabelId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BugLabelRepository extends JpaRepository<BugLabel, BugLabelId> {
    List<BugLabel> findByBugId(Integer bugId);
    List<BugLabel> findByLabelId(Integer labelId);
    void deleteByBugId(Integer bugId);
    void deleteByBugIdAndLabelId(Integer bugId, Integer labelId);
    boolean existsByBugIdAndLabelId(Integer bugId, Integer labelId);
}