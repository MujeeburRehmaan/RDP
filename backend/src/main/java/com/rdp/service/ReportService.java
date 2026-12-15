package com.rdp.service;

import com.rdp.dto.ApiDtos.*;
import com.rdp.entity.*;
import com.rdp.exception.ApiException;
import com.rdp.mapper.ApiMapper;
import com.rdp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ReportService {
    private final UserReportRepository reports;
    private final AppUserRepository users;
    private final DonationRepository donations;
    private final ConversationRepository conversations;
    private final ChatMessageRepository messages;
    private final CurrentUserService current;
    private final ApiMapper mapper;
    public ReportService(UserReportRepository reports, AppUserRepository users, DonationRepository donations,
                         ConversationRepository conversations, ChatMessageRepository messages,
                         CurrentUserService current, ApiMapper mapper) {
        this.reports = reports; this.users = users; this.donations = donations;
        this.conversations = conversations; this.messages = messages;
        this.current = current; this.mapper = mapper;
    }
    @Transactional
    public ReportView create(String email, ReportInput input) {
        AppUser reporter = current.require(email);
        if ((input.reportedUserId() == null) == (input.donationId() == null))
            throw ApiException.badRequest("Report either a user or a donation.");
        UserReport report = new UserReport(); report.setReporter(reporter); report.setReason(input.reason().trim());
        report.setDetails(input.details() == null ? null : input.details().trim());
        if (input.reportedUserId() != null) {
            if (input.reportedUserId().equals(reporter.getId())) throw ApiException.badRequest("You cannot report your own account.");
            AppUser reportedUser = users.findById(input.reportedUserId())
                    .orElseThrow(() -> ApiException.notFound("User not found."));
            report.setReportedUser(reportedUser);
            if (input.conversationId() != null) {
                Conversation conversation = conversations.findById(input.conversationId())
                        .orElseThrow(() -> ApiException.notFound("Conversation not found."));
                boolean reporterIsParticipant = conversation.getDonor().getId().equals(reporter.getId())
                        || conversation.getRecipient().getId().equals(reporter.getId());
                boolean reportedIsParticipant = conversation.getDonor().getId().equals(reportedUser.getId())
                        || conversation.getRecipient().getId().equals(reportedUser.getId());
                if (!reporterIsParticipant || !reportedIsParticipant)
                    throw ApiException.forbidden("The reported person must be part of the selected conversation.");
                report.setConversation(conversation);
            }
        } else {
            if (input.conversationId() != null)
                throw ApiException.badRequest("A conversation can only be attached to a person report.");
            report.setDonation(donations.findById(input.donationId()).orElseThrow(() -> ApiException.notFound("Donation not found.")));
        }
        return mapper.report(reports.save(report));
    }
    @Transactional(readOnly = true)
    public List<ReportView> all() { return reports.findAllByOrderByCreatedAtDesc().stream().map(mapper::report).toList(); }
    @Transactional(readOnly = true)
    public List<MessageView> chat(Long reportId) {
        UserReport report = reports.findById(reportId)
                .orElseThrow(() -> ApiException.notFound("Report not found."));
        if (report.getReportedUser() == null)
            throw ApiException.badRequest("This report is about a listing, not a person.");
        Conversation conversation = report.getConversation();
        if (conversation == null) {
            AppUser reporter = report.getReporter();
            AppUser reported = report.getReportedUser();
            if (reporter.getRole() == Role.DONOR && reported.getRole() == Role.RECIPIENT) {
                conversation = conversations.findByDonorIdAndRecipientId(reporter.getId(), reported.getId())
                        .orElse(null);
            } else if (reporter.getRole() == Role.RECIPIENT && reported.getRole() == Role.DONOR) {
                conversation = conversations.findByDonorIdAndRecipientId(reported.getId(), reporter.getId())
                        .orElse(null);
            }
        }
        if (conversation == null) return List.of();
        return messages.findTop100ByConversationIdOrderByCreatedAtAsc(conversation.getId())
                .stream().map(mapper::message).toList();
    }
    @Transactional
    public ReportView update(Long id, ReportStatus status) {
        UserReport report = reports.findById(id).orElseThrow(() -> ApiException.notFound("Report not found."));
        report.setStatus(status);
        return mapper.report(report);
    }
}
