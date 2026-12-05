package com.courier.parcel;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    boolean existsByParcelNumber(String parcelNumber);
}
