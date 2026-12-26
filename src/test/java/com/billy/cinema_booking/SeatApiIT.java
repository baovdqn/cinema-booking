package com.billy.cinema_booking;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class SeatApiIT extends IntegrationTest {

    @Test
    void seatLayout_isSavedOnce_andKeepsDeclaredRowOrder() throws Exception {
        long room = aRoom(aCinema(), "R1");
        String layout = """
                {"rows": [{"row": "B", "seatCount": 2, "seatType": "VIP"},
                          {"row": "AA", "seatCount": 1, "seatType": "COUPLE"}]}""";
        post("/rooms/" + room + "/seats", layout).andExpect(status().isCreated());

        get("/rooms/" + room + "/seats")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSeats").value(3))
                .andExpect(jsonPath("$.rows[*].row").value(contains("B", "AA")));
        post("/rooms/" + room + "/seats", layout).andExpect(status().isConflict());
    }

    /** Service không gọi save(): chỉ có DB thật mới chứng minh được dirty checking đã ghi xuống. */
    @Test
    void patchSeat_isPersistedByDirtyChecking() throws Exception {
        long room = aRoomWithSeats(aCinema(), "R1");
        long seat = count("SELECT min(id) FROM seat WHERE room_id = ?", room);

        send(HttpMethod.PATCH, "/seats/" + seat, "{\"seatType\": \"VIP\", \"isActive\": false}")
                .andExpect(status().isOk());

        get("/rooms/" + room + "/seats")
                .andExpect(jsonPath("$.rows[0].seats[0].seatType").value("VIP"))
                .andExpect(jsonPath("$.rows[0].seats[0].isActive").value(false));
    }

    @Test
    void unknownRoomOrSeat_returns404() throws Exception {
        get("/rooms/999/seats").andExpect(status().isNotFound());
        send(HttpMethod.PATCH, "/seats/999", "{\"isActive\": false}").andExpect(status().isNotFound());
    }
}
