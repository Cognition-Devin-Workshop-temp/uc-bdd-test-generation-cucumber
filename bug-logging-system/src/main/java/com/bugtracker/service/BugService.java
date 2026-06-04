package com.bugtracker.service;

import com.bugtracker.model.Bug;
import com.bugtracker.model.BugStatus;
import com.bugtracker.repository.BugRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BugService {

    private final BugRepository bugRepository;

    public BugService(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    public List<Bug> getAllBugs() {
        return bugRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Bug> getBugById(Long id) {
        return bugRepository.findById(id);
    }

    public Bug createBug(Bug bug, String reportedBy) {
        bug.setReportedBy(reportedBy);
        bug.setStatus(BugStatus.NEW);
        return bugRepository.save(bug);
    }

    public Bug updateBug(Bug bug) {
        return bugRepository.save(bug);
    }

    public Bug transitionStatus(Long id, BugStatus newStatus) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bug not found with id: " + id));
        bug.setStatus(newStatus);
        return bugRepository.save(bug);
    }

    public Bug assignBug(Long id, String assignee) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bug not found with id: " + id));
        bug.setAssignedTo(assignee);
        if (bug.getStatus() == BugStatus.NEW || bug.getStatus() == BugStatus.REOPENED) {
            bug.setStatus(BugStatus.ASSIGNED);
        }
        return bugRepository.save(bug);
    }

    public void deleteBug(Long id) {
        bugRepository.deleteById(id);
    }
}
