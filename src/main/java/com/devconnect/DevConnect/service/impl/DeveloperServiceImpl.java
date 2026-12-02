package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static com.devconnect.DevConnect.service.impl.RequestFields.optional;
import static com.devconnect.DevConnect.service.impl.RequestFields.required;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse).orElseThrow(() -> notFound(id));
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.findBySkill(required(skill, "skill", 255)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(DeveloperRequest request) {
        return save(new Developer(), request);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, DeveloperRequest request) {
        Developer developer = developerRepository.findOneById(id).orElseThrow(() -> notFound(id));
        return save(developer, request);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findOneById(id).orElseThrow(() -> notFound(id));
        DeveloperRequest changes = new DeveloperRequest(
                Objects.requireNonNullElse(request.name(), developer.getName()),
                Objects.requireNonNullElse(request.email(), developer.getEmail()),
                Objects.requireNonNullElse(request.phoneNumber(), developer.getPhoneNumber()),
                Objects.requireNonNullElse(request.bio(), developer.getBio()),
                request.city() == null ? developer.getCity() : request.city(),
                request.skills() == null ? skillNames(developer) : request.skills(),
                request.yearsOfExperience() == null ? developer.getYearsOfExperience() : request.yearsOfExperience(),
                request.githubUrl() == null ? developer.getGithubInURL() : request.githubUrl(),
                request.linkedInUrl() == null ? developer.getLinkedInURL() : request.linkedInUrl()
        );
        return save(developer, changes);
    }

    private DeveloperResponse save(Developer developer, DeveloperRequest request) {
        String email = required(request.email(), "email", 255).toLowerCase(Locale.ROOT);
        String phone = required(request.phoneNumber(), "phoneNumber", 255);
        String name = required(request.name(), "name", 100);
        String bio = required(request.bio(), "bio", 1000);
        String city = optional(request.city(), "city", 255);
        String githubUrl = optional(request.githubUrl(), "githubUrl", 255);
        String linkedInUrl = optional(request.linkedInUrl(), "linkedInUrl", 255);
        Double experience = request.yearsOfExperience();
        if (experience == null || !Double.isFinite(experience) || experience < 0 || experience > 60) {
            throw new ResponseStatusException(BAD_REQUEST, "yearsOfExperience must be between 0 and 60");
        }

        Long id = developer.getId();
        List<String> requestedSkills = RequestFields.skills(request.skills());
        boolean skillsChanged = !skillNames(developer).equals(requestedSkills);
        if (id != null && !skillsChanged
                && Objects.equals(developer.getName(), name)
                && Objects.equals(developer.getEmail(), email)
                && Objects.equals(developer.getPhoneNumber(), phone)
                && Objects.equals(developer.getBio(), bio)
                && Objects.equals(developer.getCity(), city)
                && Objects.equals(developer.getGithubInURL(), githubUrl)
                && Objects.equals(developer.getLinkedInURL(), linkedInUrl)
                && Objects.equals(developer.getYearsOfExperience(), experience)) {
            return toResponse(developer);
        }
        checkContactAvailability(id, email, phone);
        if (skillsChanged) {
            developer.setSkills(resolveSkills(requestedSkills));
        }

        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(bio);
        developer.setCity(city);
        developer.setGithubInURL(githubUrl);
        developer.setLinkedInURL(linkedInUrl);
        developer.setYearsOfExperience(experience);
        if (id != null) {
            developer.markUpdated();
        }

        try {
            return toResponse(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "Email or phone number is already in use", exception);
        }
    }

    private void checkContactAvailability(Long id, String email, String phone) {
        boolean emailTaken = id == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        boolean phoneTaken = id == null
                ? developerRepository.existsByPhoneNumber(phone)
                : developerRepository.existsByPhoneNumberAndIdNot(phone, id);
        if (emailTaken || phoneTaken) {
            throw new ResponseStatusException(CONFLICT, "Email or phone number is already in use");
        }
    }

    private List<Skill> resolveSkills(List<String> names) {
        List<Skill> skills = new ArrayList<>();
        try {
            for (String name : names) {
                Skill skill = skillRepository.findByName(name)
                        .orElseGet(() -> skillRepository.save(new Skill(name)));
                skills.add(skill);
            }
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "A skill was created concurrently. Retry the request.", exception);
        }
        return skills;
    }

    private DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(developer.getId(), developer.getName(), developer.getEmail(),
                developer.getPhoneNumber(), developer.getBio(), developer.getCity(), skillNames(developer),
                developer.getYearsOfExperience(), developer.getGithubInURL(), developer.getLinkedInURL(),
                developer.getCreatedAt(), developer.getUpdatedAt());
    }

    private List<String> skillNames(Developer developer) {
        return developer.getSkills().stream().map(Skill::getName).toList();
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(NOT_FOUND, "Developer " + id + " was not found");
    }
}
