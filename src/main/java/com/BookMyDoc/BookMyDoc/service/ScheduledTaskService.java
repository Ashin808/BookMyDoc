package com.BookMyDoc.BookMyDoc.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;
import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;

@Service
public class ScheduledTaskService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Scheduled(fixedRate = 3600000) // runs every 1 hour
    public void markCompletedAppointments() {
        List<Appointment> past = appointmentRepository
                .findPastScheduledAppointments(LocalDate.now(), LocalTime.now());

        for (Appointment a : past) {
            a.setStatus(AppointmentStatus.COMPLETED);
        }

        appointmentRepository.saveAll(past);
    }
}