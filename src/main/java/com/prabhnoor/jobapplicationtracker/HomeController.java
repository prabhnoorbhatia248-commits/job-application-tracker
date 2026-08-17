package com.prabhnoor.jobapplicationtracker;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final JobApplicationRepository jobApplicationRepository;

    public HomeController(JobApplicationRepository jobApplicationRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ApplicationStatus status,
            Model model) {

        List<JobApplication> allApplications =
                jobApplicationRepository.findAll();

        List<JobApplication> applications = allApplications.stream()
                .filter(job -> search == null || search.isBlank()
                        || job.getCompanyName().toLowerCase()
                                .contains(search.toLowerCase())
                        || job.getRole().toLowerCase()
                                .contains(search.toLowerCase()))
                .filter(job -> status == null || job.getStatus() == status)
                .toList();

        model.addAttribute("jobApplication", new JobApplication());
        model.addAttribute("applications", applications);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("selectedStatus", status);

        model.addAttribute("totalCount", allApplications.size());
        model.addAttribute("appliedCount", countByStatus(
                allApplications, ApplicationStatus.APPLIED));
        model.addAttribute("interviewCount", countByStatus(
                allApplications, ApplicationStatus.INTERVIEW));
        model.addAttribute("offerCount", countByStatus(
                allApplications, ApplicationStatus.OFFER));

        return "index";
    }

    private long countByStatus(
            List<JobApplication> applications,
            ApplicationStatus status) {

        return applications.stream()
                .filter(job -> job.getStatus() == status)
                .count();
    }

    @PostMapping("/applications")
    public String addApplication(
            @ModelAttribute JobApplication jobApplication) {

        jobApplicationRepository.save(jobApplication);
        return "redirect:/";
    }

    @GetMapping("/applications/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        JobApplication jobApplication = jobApplicationRepository
                .findById(id)
                .orElseThrow();

        model.addAttribute("jobApplication", jobApplication);
        model.addAttribute("statuses", ApplicationStatus.values());

        return "edit";
    }

    @PostMapping("/applications/{id}/edit")
    public String updateApplication(
            @PathVariable Long id,
            @ModelAttribute JobApplication updatedApplication) {

        JobApplication existingApplication = jobApplicationRepository
                .findById(id)
                .orElseThrow();

        existingApplication.setCompanyName(updatedApplication.getCompanyName());
        existingApplication.setRole(updatedApplication.getRole());
        existingApplication.setApplicationDate(updatedApplication.getApplicationDate());
        existingApplication.setStatus(updatedApplication.getStatus());

        jobApplicationRepository.save(existingApplication);
        return "redirect:/";
    }

    @PostMapping("/applications/{id}/delete")
    public String deleteApplication(@PathVariable Long id) {
        jobApplicationRepository.deleteById(id);
        return "redirect:/";
    }
}