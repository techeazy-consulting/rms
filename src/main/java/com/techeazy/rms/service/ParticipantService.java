package com.techeazy.rms.service;

import com.techeazy.dms.config.tenant.TenantInfo;
import com.techeazy.dms.entity.Response;
import com.techeazy.rms.dto.InterestStatusCountDto;
import com.techeazy.rms.model.Campaign;
import com.techeazy.rms.model.Participant;
import com.techeazy.rms.model.enumeration.InterestStatus;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface ParticipantService {
    Response getAllParticipants(int pageNumber, int pageSize);

    Response getParticipantsByFilter(int pageNumber, int pageSize, List<String> expLevels, List<String> passingYears, List<Long> campaignIds, List<InterestStatus> interestStatus);

    Response getParticipantByEmailId(String emailId);

    List<Participant> getParticipantByCampaignIds(List<String> campaignIds);

    Response downloadParticipantsInCSV(HttpServletResponse response, List<Long> campaignIds, List<InterestStatus> interestStatus);

    void createBulkStudentByCampaignName(String campaignName, String classId, String className);

    void createParticipantByCsv(Campaign campaign, MultipartFile file);

    void saveParticipantInDBService(TenantInfo currentTenant);

    List<InterestStatusCountDto> getInterestStatusCount(LocalDate startDate, LocalDate endDate);
}
