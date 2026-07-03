package com.example.demo.config;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SystemUserRepository userRepository;
    private final OrganizationRepository orgRepository;
    private final OpportunityRepository opportunityRepository;
    private final VolunteerEnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(SystemUserRepository userRepository,
                      OrganizationRepository orgRepository,
                      OpportunityRepository opportunityRepository,
                      VolunteerEnrollmentRepository enrollmentRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.orgRepository = orgRepository;
        this.opportunityRepository = opportunityRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // Admin
        SystemUser admin = new SystemUser();
        admin.setUsername("admin");
        admin.setEmail("admin@volunteerview.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setFullName("Platform Admin");
        admin.setRole(SystemUser.Role.PLATFORM_ADMIN);
        admin.setStatus(SystemUser.UserStatus.APPROVED);
        admin.setIsActive(true);
        userRepository.save(admin);

        // Org 1 + Coordinator 1
        SystemUser coord1 = createCoordinator("coordinator", "coordinator@example.com", "Coordinator One");
        Organization org1 = createOrg("Helping Hands", "A non-profit organization helping the community.", "123 Main St", "contact@helpinghands.org", coord1);
        coord1.setOrganization(org1);
        userRepository.save(coord1);

        // Org 2 + Coordinator 2
        SystemUser coord2 = createCoordinator("coordinator2", "coord2@example.com", "Coordinator Two");
        Organization org2 = createOrg("Green Peace", "Protecting the environment and promoting peace.", "456 Earth Way", "contact@greenpeace.org", coord2);
        coord2.setOrganization(org2);
        userRepository.save(coord2);

        // Org 3 + Coordinator 3
        SystemUser coord3 = createCoordinator("coordinator3", "coord3@example.com", "Coordinator Three");
        Organization org3 = createOrg("Safe Haven Animal Shelter", "Rescuing and rehoming abandoned animals.", "789 Pet Lane", "contact@safehaven.org", coord3);
        coord3.setOrganization(org3);
        userRepository.save(coord3);

        // Volunteer
        SystemUser volunteer = new SystemUser();
        volunteer.setUsername("volunteer");
        volunteer.setEmail("volunteer@example.com");
        volunteer.setPasswordHash(passwordEncoder.encode("password123"));
        volunteer.setFullName("Volunteer User");
        volunteer.setRole(SystemUser.Role.VOLUNTEER);
        volunteer.setStatus(SystemUser.UserStatus.APPROVED);
        volunteer.setIsActive(true);
        userRepository.save(volunteer);

        // Six opportunities
        Opportunity o1 = createOpportunity("Food Drive", "Collect and distribute food.", "Community Center", org1);
        Opportunity o2 = createOpportunity("Tree Planting", "Plant trees in the park.", "City Park", org2);
        Opportunity o3 = createOpportunity("Beach Cleanup", "Clean the local beach.", "Sunny Beach", org2);
        Opportunity o4 = createOpportunity("Tutoring Kids", "Tutor underprivileged children.", "Library", org1);
        Opportunity o5 = createOpportunity("Animal Shelter Help", "Help care for shelter animals.", "789 Pet Lane", org3);
        Opportunity o6 = createOpportunity("Elderly Care", "Assist elderly residents.", "Senior Center", org1);

        List<Opportunity> opps = List.of(o1, o2, o3, o4, o5, o6);
        List<VolunteerEnrollment.EnrollmentStatus> statuses = List.of(
            VolunteerEnrollment.EnrollmentStatus.PENDING,
            VolunteerEnrollment.EnrollmentStatus.APPROVED,
            VolunteerEnrollment.EnrollmentStatus.STARTED,
            VolunteerEnrollment.EnrollmentStatus.COMPLETED,
            VolunteerEnrollment.EnrollmentStatus.REJECTED,
            VolunteerEnrollment.EnrollmentStatus.CANCELLED
        );

        for (int i = 0; i < opps.size(); i++) {
            VolunteerEnrollment enrollment = new VolunteerEnrollment();
            enrollment.setVolunteer(volunteer);
            enrollment.setOpportunity(opps.get(i));
            enrollment.setStatus(statuses.get(i));
            if (statuses.get(i) == VolunteerEnrollment.EnrollmentStatus.COMPLETED)
                enrollment.setHoursLogged(4.0);
            enrollmentRepository.save(enrollment);
        }
    }

    private SystemUser createCoordinator(String username, String email, String fullName) {
        SystemUser u = new SystemUser();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode("password123"));
        u.setFullName(fullName);
        u.setRole(SystemUser.Role.ORGANIZATION_COORDINATOR);
        u.setStatus(SystemUser.UserStatus.APPROVED);
        u.setIsActive(true);
        return userRepository.save(u);
    }

    private Organization createOrg(String name, String mission, String address, String contactEmail, SystemUser coordinator) {
        Organization org = new Organization();
        org.setName(name);
        org.setMission(mission);
        org.setAddress(address);
        org.setContactEmail(contactEmail);
        org.setStatus(Organization.OrganizationStatus.APPROVED);
        org.setCoordinator(coordinator);
        return orgRepository.save(org);
    }

    private Opportunity createOpportunity(String title, String description, String location, Organization org) {
        Opportunity opp = new Opportunity();
        opp.setTitle(title);
        opp.setDescription(description);
        opp.setLocation(location);
        opp.setCategory("Community");
        opp.setScheduledDate(LocalDate.now().plusDays(7));
        opp.setStartTime(LocalTime.of(9, 0));
        opp.setEndTime(LocalTime.of(13, 0));
        opp.setMaxCapacity(20);
        opp.setEnrolledCount(1);
        opp.setStatus(Opportunity.OpportunityStatus.OPEN);
        opp.setOrganization(org);
        return opportunityRepository.save(opp);
    }
}
