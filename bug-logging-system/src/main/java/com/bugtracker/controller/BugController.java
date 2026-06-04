package com.bugtracker.controller;

import com.bugtracker.model.Bug;
import com.bugtracker.model.BugPriority;
import com.bugtracker.model.BugStatus;
import com.bugtracker.service.BugService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bugs")
public class BugController {

    private final BugService bugService;

    public BugController(BugService bugService) {
        this.bugService = bugService;
    }

    @GetMapping
    public String listBugs(Model model) {
        model.addAttribute("bugs", bugService.getAllBugs());
        return "bug-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("bug", new Bug());
        model.addAttribute("priorities", BugPriority.values());
        return "bug-form";
    }

    @PostMapping("/new")
    public String createBug(@Valid @ModelAttribute("bug") Bug bug,
                            BindingResult result,
                            Model model,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("priorities", BugPriority.values());
            return "bug-form";
        }
        bugService.createBug(bug, authentication.getName());
        redirectAttributes.addFlashAttribute("success", "Bug created successfully!");
        return "redirect:/bugs";
    }

    @GetMapping("/{id}")
    public String viewBug(@PathVariable Long id, Model model) {
        Bug bug = bugService.getBugById(id)
                .orElseThrow(() -> new RuntimeException("Bug not found"));
        model.addAttribute("bug", bug);
        model.addAttribute("statuses", BugStatus.values());
        return "bug-detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam("status") BugStatus status,
                               RedirectAttributes redirectAttributes) {
        bugService.transitionStatus(id, status);
        redirectAttributes.addFlashAttribute("success",
                "Bug status updated to " + status.getDisplayName());
        return "redirect:/bugs/" + id;
    }

    @PostMapping("/{id}/assign")
    public String assignBug(@PathVariable Long id,
                            @RequestParam("assignee") String assignee,
                            RedirectAttributes redirectAttributes) {
        bugService.assignBug(id, assignee);
        redirectAttributes.addFlashAttribute("success",
                "Bug assigned to " + assignee);
        return "redirect:/bugs/" + id;
    }

    @PostMapping("/{id}/resolve")
    public String resolveBug(@PathVariable Long id,
                             @RequestParam("resolution") String resolution,
                             RedirectAttributes redirectAttributes) {
        Bug bug = bugService.getBugById(id)
                .orElseThrow(() -> new RuntimeException("Bug not found"));
        bug.setResolution(resolution);
        bug.setStatus(BugStatus.FIXED);
        bugService.updateBug(bug);
        redirectAttributes.addFlashAttribute("success", "Bug marked as Fixed");
        return "redirect:/bugs/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteBug(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bugService.deleteBug(id);
        redirectAttributes.addFlashAttribute("success", "Bug deleted successfully!");
        return "redirect:/bugs";
    }
}
