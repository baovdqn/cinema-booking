package com.billy.cinema_booking;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class CinemaAndRoomApiIT extends IntegrationTest {

    @Test
    void deletedCinema_disappearsTogetherWithItsRooms() throws Exception {
        long cinema = aCinema();
        long room = aRoom(cinema, "R1");
        get("/rooms/" + room).andExpect(status().isOk()).andExpect(jsonPath("$.cinemaId").value(cinema));

        delete("/cinemas/" + cinema).andExpect(status().isNoContent());

        get("/cinemas/" + cinema).andExpect(status().isNotFound());
        get("/cinemas").andExpect(jsonPath("$.totalElements").value(0));
        get("/rooms/" + room).andExpect(status().isNotFound());
        get("/rooms").andExpect(jsonPath("$.totalElements").value(0));
        post("/rooms", "{\"name\": \"R2\", \"cinemaId\": %d}".formatted(cinema))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void updateCinema_canReactivate() throws Exception {
        long cinema = aCinema();
        delete("/cinemas/" + cinema).andExpect(status().isNoContent());

        put("/cinemas/" + cinema, """
                {"name": "Mới", "address": "2 Bà Triệu", "city": "Hà Nội", "isActive": true}""")
                .andExpect(status().isOk());

        get("/cinemas/" + cinema).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Mới"));
    }

    @Test
    void listRooms_filtersByCinema_andHidesInactiveRooms() throws Exception {
        long cinema = aCinema();
        long other = aCinema();
        aRoom(cinema, "R1");
        long inactive = aRoom(cinema, "R2");
        aRoom(other, "R3");
        delete("/rooms/" + inactive).andExpect(status().isNoContent());

        get("/rooms?cinemaId=" + cinema).andExpect(jsonPath("$.data[*].name").value(contains("R1")));
        get("/rooms").andExpect(jsonPath("$.data[*].name").value(contains("R1", "R3")));
    }

    @Test
    void roomName_isUniquePerCinema_evenWhenTheOtherRoomIsInactive() throws Exception {
        long cinema = aCinema();
        long room = aRoom(cinema, "R1");
        long second = aRoom(cinema, "R2");
        delete("/rooms/" + room).andExpect(status().isNoContent());

        post("/rooms", "{\"name\": \" R1 \", \"cinemaId\": %d}".formatted(cinema)).andExpect(status().isConflict());
        put("/rooms/" + second, "{\"name\": \"R1\"}").andExpect(status().isConflict());
        put("/rooms/" + second, "{\"name\": \"R2\"}").andExpect(status().isOk());
        aRoom(aCinema(), "R1");
    }
}
