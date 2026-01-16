package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.RatioDigestRepository;
import com.project.ratio_app.requests.RatioDigestPostRequest;
import com.project.ratio_app.requests.RatioDigestPutRequest;
import com.project.ratio_app.responses.RatioDigestResponse;
import com.project.ratio_app.util.RatioDigestCreator;
import com.project.ratio_app.util.UserCreator;

@ExtendWith(MockitoExtension.class)
public class RatioDigestServiceTest {
    @InjectMocks
    private RatioDigestService ratioDigestService;

    @Mock
    private RatioDigestRepository ratioDigestRepositoryMock;

    @Mock
    private UserService userServiceMock;

    private User user;

    @BeforeEach
    void setup(){
        user = UserCreator.createValidUser(1L, "user", "user@mail", "thisPass");
    }

    Page<RatioDigest> createMockPage() {
        RatioDigest response =
            RatioDigestCreator.createRatioDigest(
                user, null, null, null, null, null, null
            );

        return new PageImpl<>(List.of(response));
    }

    @Test
    @DisplayName("getRatioDigest returns a page of response when successful")
    void getRatioDigests_returnsPageDigest_WhenSuccessful(){
        Page<RatioDigest> mockPage = createMockPage();
        PageRequest pageable = PageRequest.of(0, 10);

        when(ratioDigestRepositoryMock.findAll(pageable)).thenReturn(
            mockPage);
        Page<RatioDigestResponse> result = ratioDigestService.getRatioDigests(pageable);

        Assertions.assertThat(result).hasSize(1);

        RatioDigest source = mockPage.getContent().get(0);
        RatioDigestResponse response = result.getContent().get(0);

        Assertions.assertThat(source.getId()).isEqualTo(response.getId());
        Assertions.assertThat(source.getUser().getId()).isEqualTo(response.getUserId());
        Assertions.assertThat(source.getMinutesOfDay()).isEqualTo(response.getMinutesOfDay());
    }

    @Test
    @DisplayName("getRatioDigestByUser returns a page of response when successful")
    void getRatioDigestsByUser_returnsPageDigest_WhenSuccessful(){
        Page<RatioDigest> mockPage = createMockPage();
        PageRequest pageable = PageRequest.of(0, 10);

        when(userServiceMock.loadUserByUsername(user.getUsername())).thenReturn(
            user);
        when(ratioDigestRepositoryMock.findAllByUser_Id(user.getId(), pageable)).thenReturn(
            mockPage);
        Page<RatioDigestResponse> result = ratioDigestService.getRatioDigestsByUser(user.getUsername(), pageable);

        Assertions.assertThat(result).hasSize(1);

        RatioDigest source = mockPage.getContent().get(0);
        RatioDigestResponse response = result.getContent().get(0);

        Assertions.assertThat(source.getId()).isEqualTo(response.getId());
        Assertions.assertThat(source.getUser().getId()).isEqualTo(response.getUserId());
        Assertions.assertThat(source.getMinutesOfDay()).isEqualTo(response.getMinutesOfDay());
    }

    @Test
    @DisplayName("postRatioDigest creates digest and returns response")
    void postRatioDigest_returnsResponse_WhenSuccessful() {
        RatioDigestPostRequest request = new RatioDigestPostRequest(
            "usd",
            1000L,
            Set.of("eur", "brl"),
            Set.of(720),
            "UTC",
            "My digest"
        );

        when(userServiceMock.loadUserByUsername(user.getUsername()))
            .thenReturn(user);

        when(ratioDigestRepositoryMock.save(any(RatioDigest.class)))
            .thenAnswer(invocation -> {
                RatioDigest rd = invocation.getArgument(0);
                rd.setId(1L);
                return rd;
            });

        RatioDigestResponse response =
            ratioDigestService.postRatioDigest(request, user.getUsername());

        Assertions.assertThat(response).isNotNull();
        Assertions.assertThat(response.getId()).isEqualTo(1L);
        Assertions.assertThat(response.getUserId()).isEqualTo(user.getId());
        Assertions.assertThat(response.getMinutesOfDay()).containsExactly(720);
    }

    @Test
    @DisplayName("putRatioDigest updates digest when owned by user")
    void putRatioDigest_updatesDigest_WhenSuccessful() {
        RatioDigest originalRD =
            RatioDigestCreator.createRatioDigest(
                user,
                "usd",
                1000L,
                Set.of("eur"),
                Set.of(600),
                "UTC",
                "Old alias"
            );
        originalRD.setId(1L);

        RatioDigestPutRequest request = new RatioDigestPutRequest(
            "brl",
            2000L,
            Set.of("usd"),
            Set.of(720),
            "America/Sao_Paulo",
            "Updated alias"
        );

        when(userServiceMock.loadUserByUsername(user.getUsername()))
            .thenReturn(user);

        when(ratioDigestRepositoryMock.findByIdAndUser(1L, user))
            .thenReturn(Optional.of(originalRD));

        RatioDigestResponse response =
            ratioDigestService.putRatioDigest(1L, request, user.getUsername());

        Assertions.assertThat(response.getBaseCurrencyCode()).isEqualTo("brl");
        Assertions.assertThat(response.getUnitAmount()).isEqualTo(2000L);
        Assertions.assertThat(response.getAlias()).isEqualTo("Updated alias");
    }

    @Test
    @DisplayName("putRatioDigest throws when digest not found for user")
    void putRatioDigest_throwsException_WhenNotFound() {
        RatioDigestPutRequest request = new RatioDigestPutRequest(
            "usd", 1000L, Set.of("eur"), Set.of(720), "UTC", null
        );

        when(userServiceMock.loadUserByUsername(user.getUsername()))
            .thenReturn(user);

        when(ratioDigestRepositoryMock.findByIdAndUser(1L, user))
            .thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() ->
            ratioDigestService.putRatioDigest(1L, request, user.getUsername())
        ).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteRatioDigest deletes digest when owned by user")
    void deleteRatioDigest_deletesDigest_WhenSuccessful() {
        RatioDigest ratioDigest =
            RatioDigestCreator.createRatioDigest(
                user, null, null, null, null, null, null
            );
        ratioDigest.setId(1L);

        when(userServiceMock.loadUserByUsername(user.getUsername()))
            .thenReturn(user);

        when(ratioDigestRepositoryMock.findByIdAndUser(1L, user))
            .thenReturn(Optional.of(ratioDigest));
        doNothing().when(ratioDigestRepositoryMock).delete(ratioDigest);


        Assertions.assertThatCode(() -> ratioDigestService.deleteRatioDigest(1L, user.getUsername()))
            .doesNotThrowAnyException();
        verify(ratioDigestRepositoryMock).delete(ratioDigest);
    }

    @Test
    @DisplayName("deleteRatioDigest throws when digest not found")
    void deleteRatioDigest_throwsException_WhenNotFound() {
        when(userServiceMock.loadUserByUsername(user.getUsername()))
            .thenReturn(user);
        when(ratioDigestRepositoryMock.findByIdAndUser(1L, user))
            .thenReturn(Optional.empty());


        Assertions.assertThatThrownBy(() ->
            ratioDigestService.deleteRatioDigest(1L, user.getUsername())
        ).isInstanceOf(ResourceNotFoundException.class);
    }
}
