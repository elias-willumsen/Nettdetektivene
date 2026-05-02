package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAssetType;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.AvatarAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarAssetSelectionRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarUnlockedAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RegistrationService}.
 * Verifies registration persistence, school assignment and default avatar setup.
 */
@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SchoolRepository schoolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserAvatarRepository userAvatarRepository;

    @Mock
    private AvatarAssetRepository avatarAssetRepository;

    @Mock
    private UserAvatarUnlockedAssetRepository userAvatarUnlockedAssetRepository;

    @Mock
    private UserAvatarAssetSelectionRepository userAvatarAssetSelectionRepository;

    @InjectMocks
    private RegistrationService registrationService;

    @BeforeEach
    void setUp() {
        AvatarAssetType objectType = new AvatarAssetType();
        objectType.setTypeName("object");

        AvatarAsset starterAsset = new AvatarAsset();
        starterAsset.setAssetKey("detective_hat");
        starterAsset.setAssetType(objectType);

        when(userAvatarRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        when(avatarAssetRepository.findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(
                eq("detective_hat"),
                eq("object")
        )).thenReturn(Optional.of(starterAsset));

        when(userAvatarUnlockedAssetRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userAvatarAssetSelectionRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * Ensures new registrations set both the primary school and the
     * school membership collection before persistence.
     */
    @Test
    void registerShouldPersistPrimarySchoolAndSchoolMemberships() {
        RegisterRequest request = new RegisterRequest(
                "newuser",
                "Password123!",
                "Ada",
                "Lovelace",
                SystemRole.PUPIL,
                "NTNU, HiOA"
        );

        School ntnu = new School("NTNU");
        School hioa = new School("HiOA");

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded-password");
        when(schoolRepository.findBySchoolName("NTNU")).thenReturn(Optional.of(ntnu));
        when(schoolRepository.findBySchoolName("HiOA")).thenReturn(Optional.of(hioa));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterResponse response = registrationService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertThat(response.message()).isEqualTo(RegistrationService.SUCCESS_MESSAGE);
        assertThat(savedUser.getUsername()).isEqualTo("newuser");
        assertThat(savedUser.getPasswordHash()).isEqualTo("encoded-password");
        assertThat(savedUser.getSchool()).isSameAs(ntnu);
        assertThat(savedUser.getSchools()).containsExactly(ntnu, hioa);
        assertThat(savedUser.getLastLoginAt()).isNull();

        verify(userAvatarRepository).save(any());
        verify(userAvatarUnlockedAssetRepository).save(any());
        verify(userAvatarAssetSelectionRepository).save(any());
    }

    /**
     * Ensures registrations create a missing school and use it as the primary school.
     */
    @Test
    void registerShouldCreateAndAssignMissingSchool() {
        RegisterRequest request = new RegisterRequest(
                "newteacher",
                "Password123!",
                "Grace",
                "Hopper",
                SystemRole.TEACHER,
                "New School"
        );

        School createdSchool = new School("New School");

        when(userRepository.findByUsername("newteacher")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded-password");
        when(schoolRepository.findBySchoolName("New School")).thenReturn(Optional.empty());
        when(schoolRepository.save(any(School.class))).thenReturn(createdSchool);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        registrationService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getSchool()).isSameAs(createdSchool);
        assertThat(savedUser.getSchools()).isEqualTo(Set.of(createdSchool));
        assertThat(savedUser.getLastLoginAt()).isNull();

        verify(userAvatarRepository).save(any());
        verify(userAvatarUnlockedAssetRepository).save(any());
        verify(userAvatarAssetSelectionRepository).save(any());
    }
}