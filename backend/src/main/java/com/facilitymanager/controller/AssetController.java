package com.facilitymanager.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.facilitymanager.dto.AssetDto;
import com.facilitymanager.entity.Asset;
import com.facilitymanager.repository.AssetRepository;
import com.facilitymanager.repository.RoomRepository;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*")
public class AssetController {

    private final AssetRepository repo;
    private final RoomRepository roomRepo;
    private final JdbcTemplate jdbc;

    public AssetController(AssetRepository repo, RoomRepository roomRepo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.roomRepo = roomRepo;
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<AssetDto> getAll(@RequestParam(required = false) String status) {
        List<Asset> list = status != null && !status.isBlank()
                ? repo.findByStatus(status)
                : repo.findAll();
        return list.stream().map(AssetDto::fromEntity).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetDto> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(a -> ResponseEntity.ok(AssetDto.fromEntity(a)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody AssetDto dto) {
        if (dto.getCardNumber() == null || dto.getCardNumber().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("thongDiep", "Số thẻ không được để trống"));
        }
        if (dto.getAssetName() == null || dto.getAssetName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("thongDiep", "Tên tài sản không được để trống"));
        }
        Asset asset = new Asset();
        dto.applyTo(asset);
        if (dto.getRoomId() != null) {
            roomRepo.findById(dto.getRoomId()).ifPresent(asset::setRoom);
        }
        if (asset.getStatus() == null) asset.setStatus("IN_USE");
        Asset saved = repo.save(asset);
        return ResponseEntity.status(HttpStatus.CREATED).body(AssetDto.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody AssetDto dto) {
        return repo.findById(id).map(asset -> {
            dto.applyTo(asset);
            if (dto.getRoomId() != null) {
                roomRepo.findById(dto.getRoomId()).ifPresent(asset::setRoom);
            }
            return ResponseEntity.ok(AssetDto.fromEntity(repo.save(asset)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        jdbc.update("DELETE FROM asset_liquidations WHERE asset_id = ?", id);
        jdbc.update("DELETE FROM asset_ratings WHERE asset_id = ?", id);
        jdbc.update("DELETE FROM asset_transfers WHERE asset_id = ?", id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
