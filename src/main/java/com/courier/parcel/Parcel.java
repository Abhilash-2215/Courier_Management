package com.courier.parcel;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "parcel")
public class Parcel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long parcelId;

    @NotBlank(message = "parcelNumber is required")
    @Column(unique = true, nullable = false)
    private String parcelNumber;

    @NotBlank(message = "senderName is required")
    private String senderName;

    @NotBlank(message = "receiverName is required")
    private String receiverName;

    @NotNull(message = "parcelWeight is required")
    @Positive(message = "parcelWeight must be greater than 0")
    private Double parcelWeight;

    @NotBlank(message = "parcelType is required")
    private String parcelType;

    @NotBlank(message = "deliveryAddress is required")
    private String deliveryAddress;

    @NotBlank(message = "deliveryStatus is required")
    private String deliveryStatus;

    @NotNull(message = "bookingDate is required")
    private LocalDate bookingDate;

    public Parcel() {}

    public Long getParcelId() { return parcelId; }
    public void setParcelId(Long parcelId) { this.parcelId = parcelId; }
    public String getParcelNumber() { return parcelNumber; }
    public void setParcelNumber(String parcelNumber) { this.parcelNumber = parcelNumber; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public Double getParcelWeight() { return parcelWeight; }
    public void setParcelWeight(Double parcelWeight) { this.parcelWeight = parcelWeight; }
    public String getParcelType() { return parcelType; }
    public void setParcelType(String parcelType) { this.parcelType = parcelType; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
}
