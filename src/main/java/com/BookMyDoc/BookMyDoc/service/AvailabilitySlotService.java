package com.BookMyDoc.BookMyDoc.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.AvailabilitySlot;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.enums.SlotStatus;
import com.BookMyDoc.BookMyDoc.repository.AvailabilitySlotRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;

@Service
public class AvailabilitySlotService {

	@Autowired
	private AvailabilitySlotRepository slotRepository;

	@Autowired
	private DoctorDetailsRepository doctorRepository;

	public void createAvailability(String email, LocalDate date, LocalTime start, LocalTime end,
			int slotDurationMinutes) {

		DoctorDetails doctor = doctorRepository.findByUser_Email(email);

		LocalTime current = start;

		while (!current.plusMinutes(slotDurationMinutes).isAfter(end)) {

			AvailabilitySlot slot = new AvailabilitySlot();

			slot.setDoctor(doctor);
			slot.setSlotDate(date);
			slot.setStartTime(current);
			slot.setEndTime(current.plusMinutes(slotDurationMinutes));
			slot.setStatus(SlotStatus.AVAILABLE);

			slotRepository.save(slot);

			current = current.plusMinutes(slotDurationMinutes);
		}
	}

	public List<AvailabilitySlot> getSlotsByDoctor(Long doctorId) {
		return slotRepository.findByDoctor_Id(doctorId);

	}

//	++++++++++++++++++++++++++++++++++++++Slot For Next & Days++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	public void createSlotsForNext7Days(String email, int slotDurationMinutes, LocalTime dayStart, LocalTime dayEnd) {

		DoctorDetails doctor = doctorRepository.findByUser_Email(email);
		LocalDate today = LocalDate.now();

		for (int i = 0; i < 7; i++) {

			LocalDate date = today.plusDays(i);

			List<AvailabilitySlot> existing = slotRepository.findByDoctor_IdAndSlotDate(doctor.getId(), date);


			existing.stream().filter(slot -> slot.getStatus() != SlotStatus.BOOKED).forEach(slotRepository::delete);


			LocalTime current = dayStart;

			while (!current.plusMinutes(slotDurationMinutes).isAfter(dayEnd)) {

				AvailabilitySlot slot = new AvailabilitySlot();
				slot.setDoctor(doctor);
				slot.setSlotDate(date);
				slot.setStartTime(current);
				slot.setEndTime(current.plusMinutes(slotDurationMinutes));
				slot.setStatus(SlotStatus.AVAILABLE);

				slotRepository.save(slot);

				current = current.plusMinutes(slotDurationMinutes);
			}
		}
	}

//	public void blockDay(Long doctorId, LocalDate date) {
//	    List<AvailabilitySlot> slots = slotRepository.findByDoctor_IdAndSlotDate(doctorId, date);
//	    for (AvailabilitySlot slot : slots) {
//	        if (slot.getStatus() != SlotStatus.BOOKED) {
//	            slot.setStatus(SlotStatus.BLOCKED);
//	            slotRepository.save(slot);
//	        }
//	    }
//	}
//	
	public void blockDay(Long doctorId, LocalDate date) {

		List<AvailabilitySlot> slots = slotRepository.findByDoctor_IdAndSlotDate(doctorId, date);

		for (AvailabilitySlot slot : slots) {
			if (!slot.getStatus().name().equals("BOOKED")) {
				slot.setStatus(SlotStatus.BLOCKED);
			}
		}

		slotRepository.saveAll(slots);
	}

	public void unblockDay(Long doctorId, LocalDate date) {

		List<AvailabilitySlot> slots = slotRepository.findByDoctor_IdAndSlotDate(doctorId, date);

		for (AvailabilitySlot slot : slots) {
			if (!slot.getStatus().name().equals("BOOKED")) {
				slot.setStatus(SlotStatus.AVAILABLE);
			}
		}

		slotRepository.saveAll(slots);
	}

	public void blockSlot(Long slotId) {

		AvailabilitySlot slot = slotRepository.findById(slotId).orElse(null);

		if (slot != null && !slot.getStatus().name().equals("BOOKED")) {
			slot.setStatus(SlotStatus.BLOCKED);
			slotRepository.save(slot);
		}
	}

	public void unblockSlot(Long slotId) {

		AvailabilitySlot slot = slotRepository.findById(slotId).orElse(null);

		if (slot != null && !slot.getStatus().name().equals("BOOKED")) {
			slot.setStatus(SlotStatus.AVAILABLE);
			slotRepository.save(slot);
		}
	}

//================================================END==================================================

	public List<AvailabilitySlot> getSlotsByDoctorAndDate(Long doctorId, LocalDate date) {
		return slotRepository.findByDoctor_IdAndSlotDate(doctorId, date);
	}

	public void deleteSlot(Long slotId) {
		slotRepository.deleteById(slotId);
	}

	public List<AvailabilitySlot> getSlotsByDoctorAndDateRange(Long doctorId, LocalDate startDate, LocalDate endDate) {

		return slotRepository.findByDoctor_IdAndSlotDateBetween(doctorId, startDate, endDate);
	}

}
