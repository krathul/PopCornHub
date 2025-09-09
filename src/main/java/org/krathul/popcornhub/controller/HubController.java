package org.krathul.popcornhub.controller;

import org.krathul.popcornhub.model.WatchRoom;
import org.krathul.popcornhub.service.WatchRoomService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api")
public class HubController {
    private WatchRoomService watchRoomService;
    private ObjectMapper objectMapper;

    public HubController(WatchRoomService watchRoomService) {
        this.watchRoomService = watchRoomService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     *
     * @param skeleton a WatchRoom object with object with a placeholder value
     *                 for roomId. eg. {"", Jane}
     * @return roomID for the created room
     */
    @PutMapping("/create")
    public ResponseEntity<?> createRoom(HttpSession session) {
        WatchRoom newWatchRoom = watchRoomService.createRoom(session.getId());
        ObjectNode objectNode = objectMapper.createObjectNode();
        objectNode.put("roomId", newWatchRoom.getRoomID());

        return ResponseEntity.ok(objectNode);
    }

    /**
     * 
     * @param roomId
     * @return roomAttendees of the room
     */
    @GetMapping("/get")
    public ResponseEntity<?> getRoom(@RequestParam String roomId, HttpSession session) {
        if (session.isNew())
            System.out.println("This is session is new");
        return watchRoomService.findRoom(roomId)
                .map(watchRoom -> {
                    ObjectNode objectNode = objectMapper.createObjectNode();
                    objectNode.putPOJO("roomJoinees", watchRoom.getRoomAttendees());

                    return ResponseEntity.ok(objectNode);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 
     * @param roomId
     * @param user
     * @return boolean
     */
    @PostMapping("/join/{roomId}")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId, @RequestBody String user, HttpSession session) {
        if (watchRoomService.addToRoom(roomId, user))
            return ResponseEntity.ok(null);

        return ResponseEntity.notFound().build();
    }
}
