package com.billy.cinema_booking.service.impl;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.CinemaRequest;
import com.billy.cinema_booking.dto.response.CinemaResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.CinemaRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.ShowtimeRepository;
import com.billy.cinema_booking.service.CinemaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CinemaServiceImpl implements CinemaService {
    private final CinemaRepository cinemaRepository;
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;

    @Override
    public PageResponse<CinemaResponse> getAllCinemas(Pageable pageable) {
        Page<Cinema> cinPage = cinemaRepository.findByIsActiveTrue(pageable);
        return PageResponse.from(cinPage.map(CinemaResponse::from));
    }

    @Override
    public CinemaResponse getCinemaById(Long id) {
        Cinema cinema = cinemaRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found with id: " + id));
        return CinemaResponse.from(cinema);
    }

    @Override
    @Transactional
    public CinemaResponse createCinema(CinemaRequest request) {
        Cinema cinema = new Cinema();
        cinema.setName(request.name());
        cinema.setAddress(request.address());
        cinema.setCity(request.city());
        if (request.isActive() != null) {
            cinema.setIsActive(request.isActive());
        }
        return CinemaResponse.from(cinemaRepository.save(cinema));
    }

    @Override
    @Transactional
    public CinemaResponse updateCinema(Long id, CinemaRequest request) {
        Cinema cinema = findCinemaOrThrow(id);
        if (Boolean.FALSE.equals(request.isActive())) {
            ensureNoUnfinishedShowtime(id);
        }
        cinema.setName(request.name());
        cinema.setAddress(request.address());
        cinema.setCity(request.city());
        if (request.isActive() != null) {
            cinema.setIsActive(request.isActive());
        }
        return CinemaResponse.from(cinemaRepository.save(cinema));
    }

    @Override
    @Transactional
    public void deleteCinema(Long id) {
        Cinema cinema = findCinemaOrThrow(id);
        ensureNoUnfinishedShowtime(id);
        cinema.setIsActive(false);
        cinemaRepository.save(cinema);
    }

    private void ensureNoUnfinishedShowtime(Long cinemaId) {
        // Khóa các phòng: việc tạo suất chiếu cũng khóa phòng trước, nên hai bên phải chờ nhau.
        roomRepository.findByCinemaIdForUpdate(cinemaId);
        if (showtimeRepository.existsByRoomCinemaIdAndEndTimeAfter(cinemaId, Instant.now())) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Rạp " + cinemaId + " còn suất chiếu chưa kết thúc, không thể ngừng hoạt động");
        }
    }

    private Cinema findCinemaOrThrow(Long id) {
        return cinemaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found with id: " + id));
    }
}
