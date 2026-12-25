package com.billy.cinema_booking.controller;

import java.util.Set;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.common.PageableValidator;
import com.billy.cinema_booking.dto.request.CreateRoomRequest;
import com.billy.cinema_booking.dto.request.UpdateRoomRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.RoomResponse;
import com.billy.cinema_booking.service.RoomService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Room", description = "Quản lý phòng chiếu trong hệ thống")
@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "createdAt", "updatedAt");

    private final RoomService roomService;

    @Operation(summary = "Lấy danh sách phòng", description = "Trả về danh sách phòng đang hoạt động (hỗ trợ lọc theo cinemaId và phân trang)")
    @GetMapping
    public PageResponse<RoomResponse> getAllRooms(
            @RequestParam(required = false) Long cinemaId,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        PageableValidator.validateSort(pageable.getSort(), SORTABLE_FIELDS);
        return roomService.getAllRooms(cinemaId, pageable);
    }

    @Operation(summary = "Lấy thông tin phòng theo ID", description = "Trả về chi tiết một phòng chiếu đang hoạt động")
    @GetMapping("/{id}")
    public RoomResponse getRoomById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    @Operation(summary = "Thêm mới phòng", description = "Tạo mới một phòng chiếu vào hệ thống")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return roomService.createRoom(request);
    }

    @Operation(summary = "Cập nhật thông tin phòng", description = "Cập nhật thông tin phòng chiếu theo ID")
    @PutMapping("/{id}")
    public RoomResponse updateRoom(@PathVariable Long id, @Valid @RequestBody UpdateRoomRequest request) {
        return roomService.updateRoom(id, request);
    }

    @Operation(summary = "Xóa phòng", description = "Ngừng hoạt động phòng chiếu theo ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
}
