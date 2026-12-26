package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.billy.cinema_booking.dto.request.CinemaRequest;
import com.billy.cinema_booking.dto.response.CinemaResponse;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.CinemaRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.ShowtimeRepository;

/** Việc chặn tắt rạp khi còn suất chiếu nằm ở DeactivateWithShowtimeTest. */
@ExtendWith(MockitoExtension.class)
class CinemaServiceImplTest {
    @Mock
    private CinemaRepository cinemaRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private ShowtimeRepository showtimeRepository;

    @InjectMocks
    private CinemaServiceImpl cinemaService;

    @Test
    void getAllCinemas_onlyListsActiveOnes() {
        PageRequest page = PageRequest.of(0, 10);
        when(cinemaRepository.findByIsActiveTrue(page)).thenReturn(new PageImpl<>(List.of(aCinema(true))));

        assertThat(cinemaService.getAllCinemas(page).data()).extracting(CinemaResponse::name).containsExactly("C");
    }

    @Test
    void createCinema_isActiveByDefault_unlessRequestSaysOtherwise() {
        when(cinemaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(cinemaService.createCinema(new CinemaRequest("C", "HN", "a", null)).isActive()).isTrue();
        assertThat(cinemaService.createCinema(new CinemaRequest("C", "HN", "a", false)).isActive()).isFalse();
    }

    @Test
    void updateCinema_withoutIsActive_keepsCurrentStatus() {
        Cinema cinema = aCinema(false);
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.save(cinema)).thenReturn(cinema);

        CinemaResponse result = cinemaService.updateCinema(1L, new CinemaRequest("New", "HCM", "b", null));

        assertThat(result.name()).isEqualTo("New");
        assertThat(result.city()).isEqualTo("HCM");
        assertThat(result.address()).isEqualTo("b");
        assertThat(result.isActive()).isFalse();
        verifyNoInteractions(showtimeRepository);
    }

    @Test
    void deleteCinema_withoutUnfinishedShowtime_deactivates() {
        Cinema cinema = aCinema(true);
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));

        cinemaService.deleteCinema(1L);

        assertThat(cinema.getIsActive()).isFalse();
    }

    @Test
    void unknownId_throwsNotFound() {
        assertThatThrownBy(() -> cinemaService.getCinemaById(9L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> cinemaService.deleteCinema(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private static Cinema aCinema(boolean active) {
        Cinema cinema = new Cinema();
        cinema.setName("C");
        cinema.setAddress("a");
        cinema.setCity("HN");
        cinema.setIsActive(active);
        return cinema;
    }
}
