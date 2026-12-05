package com.courier.parcel;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@CrossOrigin(origins = "*")
public class ParcelController {

    private final ParcelRepository repo;

    public ParcelController(ParcelRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<Parcel> create(@Valid @RequestBody Parcel parcel) {
        if (repo.existsByParcelNumber(parcel.getParcelNumber())) {
            throw new DuplicateException("Parcel number already exists: " + parcel.getParcelNumber());
        }
        parcel.setParcelId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(parcel));
    }

    @GetMapping
    public List<Parcel> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Parcel getById(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Parcel not found with id " + id));
    }

    @PutMapping("/{id}")
    public Parcel update(@PathVariable Long id, @Valid @RequestBody Parcel in) {
        Parcel p = repo.findById(id).orElseThrow(() -> new NotFoundException("Parcel not found with id " + id));
        if (!p.getParcelNumber().equals(in.getParcelNumber()) && repo.existsByParcelNumber(in.getParcelNumber())) {
            throw new DuplicateException("Parcel number already exists: " + in.getParcelNumber());
        }
        p.setParcelNumber(in.getParcelNumber());
        p.setSenderName(in.getSenderName());
        p.setReceiverName(in.getReceiverName());
        p.setParcelWeight(in.getParcelWeight());
        p.setParcelType(in.getParcelType());
        p.setDeliveryAddress(in.getDeliveryAddress());
        p.setDeliveryStatus(in.getDeliveryStatus());
        p.setBookingDate(in.getBookingDate());
        return repo.save(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Parcel not found with id " + id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
