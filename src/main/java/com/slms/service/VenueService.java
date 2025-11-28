package com.slms.service;

import com.slms.entity.Venue;
import com.slms.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VenueService {

    @Autowired
    private VenueRepository venueRepository;

    public List<Venue> findAll() {
        return venueRepository.findAll();
    }

    public Page<Venue> findAll(Pageable pageable) {
        return venueRepository.findAll(pageable);
    }

    public Optional<Venue> findById(Long id) {
        return venueRepository.findById(id);
    }

    public Venue save(Venue venue) {
        return venueRepository.save(venue);
    }

    public Venue create(String name, String address, Integer capacity) {
        Venue venue = new Venue(name, address, capacity);
        return save(venue);
    }

    public Venue update(Venue venue) {
        return venueRepository.save(venue);
    }

    public void deleteById(Long id) {
        venueRepository.deleteById(id);
    }

    public List<Venue> searchVenues(String keyword) {
        return venueRepository.findByNameContainingOrAddressContaining(keyword);
    }

    public List<Venue> findByMinCapacity(Integer minCapacity) {
        return venueRepository.findByCapacityGreaterThanEqual(minCapacity);
    }

    public List<Venue> findAllOrderByCapacity() {
        return venueRepository.findAllOrderByCapacityDesc();
    }

    public List<Venue> findByCity(String city) {
        return venueRepository.findByCity(city);
    }
}