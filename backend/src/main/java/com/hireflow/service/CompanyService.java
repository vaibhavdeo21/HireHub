package com.hireflow.service;

import com.hireflow.dto.request.CompanyRequest;
import com.hireflow.dto.request.RecruiterProfileUpdateRequest;
import com.hireflow.dto.response.CompanyResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruiterProfileResponse;
import com.hireflow.entity.Company;
import com.hireflow.entity.RecruiterProfile;
import com.hireflow.entity.User;
import com.hireflow.enums.VerificationStatus;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.CompanyRepository;
import com.hireflow.repository.RecruiterProfileRepository;
import com.hireflow.repository.UserRepository;
import com.hireflow.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> listCompanies(Pageable pageable) {
        Page<CompanyResponse> page = companyRepository.findAll(pageable).map(CompanyResponse::from);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));
        return CompanyResponse.from(company);
    }

    @Transactional(readOnly = true)
    public RecruiterProfileResponse getMyRecruiterProfile(Long userId) {
        return RecruiterProfileResponse.from(findRecruiterByUserId(userId));
    }

    @Transactional
    public RecruiterProfileResponse updateMyRecruiterProfile(Long userId, RecruiterProfileUpdateRequest request) {
        RecruiterProfile rp = findRecruiterByUserId(userId);
        User user = rp.getUser();
        user.setFullName(request.fullName().trim());
        user.setPhone(trimOrNull(request.phone()));
        userRepository.save(user);

        rp.setJobTitle(trimOrNull(request.jobTitle()));
        rp.setDepartment(trimOrNull(request.department()));
        return RecruiterProfileResponse.from(recruiterProfileRepository.save(rp));
    }

    @Transactional(readOnly = true)
    public CompanyResponse getMyCompany(Long userId) {
        RecruiterProfile rp = findRecruiterByUserId(userId);
        if (rp.getCompany() == null) {
            throw new ResourceNotFoundException("No company profile has been configured yet.");
        }
        return CompanyResponse.from(rp.getCompany());
    }

    @Transactional
    public CompanyResponse upsertMyCompany(Long userId, CompanyRequest request) {
        RecruiterProfile rp = findRecruiterByUserId(userId);
        Company company = rp.getCompany();

        if (company == null) {
            String baseSlug = SlugUtil.toSlug(request.name());
            String slug = baseSlug;
            while (companyRepository.existsBySlug(slug)) {
                slug = baseSlug + "-" + UUID.randomUUID().toString().substring(0, 6);
            }
            company = Company.builder()
                    .slug(slug)
                    .verificationStatus(VerificationStatus.PENDING)
                    .build();
        }

        company.setName(request.name().trim());
        company.setDescription(trimOrNull(request.description()));
        company.setWebsite(trimOrNull(request.website()));
        company.setIndustry(trimOrNull(request.industry()));
        company.setCompanySize(trimOrNull(request.companySize()));
        company.setLocation(trimOrNull(request.location()));
        company = companyRepository.save(company);

        if (rp.getCompany() == null) {
            rp.setCompany(company);
            recruiterProfileRepository.save(rp);
        }

        return CompanyResponse.from(company);
    }

    @Transactional
    public CompanyResponse uploadCompanyLogo(Long userId, MultipartFile file) {
        RecruiterProfile rp = findRecruiterByUserId(userId);
        Company company = rp.getCompany();
        if (company == null) {
            throw new ResourceNotFoundException("Create your company profile before uploading a logo.");
        }

        String oldUrl = company.getLogoUrl();
        FileStorageService.StoredFile stored = fileStorageService.storeImage(file, "logos");
        company.setLogoUrl("/api/v1/files/" + stored.storagePath());
        company = companyRepository.save(company);

        if (oldUrl != null && oldUrl.startsWith("/api/v1/files/")) {
            fileStorageService.deleteQuietly(oldUrl.substring("/api/v1/files/".length()));
        }
        return CompanyResponse.from(company);
    }

    public RecruiterProfile findRecruiterByUserId(Long userId) {
        return recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
