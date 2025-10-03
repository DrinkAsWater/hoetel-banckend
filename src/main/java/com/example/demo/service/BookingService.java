package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.exception.InvalidBookingRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.BookedRoom;
import com.example.demo.model.Room;
import com.example.demo.repository.BookingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService implements IBookingService {
	private final BookingRepository bookingRepository;
	private final IRoomService roomService;

	public List<BookedRoom> getAllBookingsByRoomId(Long roomId) {

		return bookingRepository.findByRoomId(roomId);
	}

	@Override
	public void cancelBooking(Long bookingId) {

		bookingRepository.deleteById(bookingId);

	}

	@Override
	public String saveBooking(Long roomId, BookedRoom bookingRequest) {
		if (bookingRequest.getCheckOutDate().isBefore(bookingRequest.getCheckInDate())) {
			throw new InvalidBookingRequestException("Check-in date must come before check-out date");
		}
//		if (bookingRequest.getCheckInDate() == null || bookingRequest.getCheckoutDate() == null) {
//		    throw new InvalidBookingRequestException("Check-in and Check-out dates are required");
//		}
//		if (bookingRequest.getCheckoutDate().isBefore(bookingRequest.getCheckInDate())) {
//		    throw new InvalidBookingRequestException("Check-in date must come before check-out date");
//		}
		Room room = roomService.getRoomByRoomId(roomId).get();
		List<BookedRoom> existingBookings = room.getBookings();
		boolean roomIsAvailable = roomIsAvailable(bookingRequest, existingBookings);
		if (roomIsAvailable) {
			room.addBooking(bookingRequest);
			bookingRepository.save(bookingRequest);
		} else {
			throw new InvalidBookingRequestException("Sorry,This room is not available for the selected dates");
		}
		return bookingRequest.getBookingConfirmationCode();
	}

	@Override
	public BookedRoom findByBookingConfirmationCode(String confirmationCode) {

		return bookingRepository.findByBookingConfirmationCode(confirmationCode).orElseThrow(
				() -> new ResourceNotFoundException("No booking found with booking code :" + confirmationCode));
	}

	@Override
	public List<BookedRoom> getAllBookings() {
		// TODO Auto-generated method stub
		return bookingRepository.findAll();
	}

	@Override
	public List<BookedRoom> getBookingsByUserEmail(String email) {
		return bookingRepository.findByGuestEmail(email);
	}

	private boolean roomIsAvailable(BookedRoom bookingRequest, List<BookedRoom> existingBookings) {
//		   if (bookingRequest.getCheckInDate() == null || bookingRequest.getCheckoutDate() == null) {
//		        throw new InvalidBookingRequestException("Check-in and Check-out dates are required");
//		    }
//
//		    for (BookedRoom existing : existingBookings) {
//		        // 如果有重疊，返回 false
//		        if (!bookingRequest.getCheckoutDate().isBefore(existing.getCheckInDate()) &&
//		            !bookingRequest.getCheckInDate().isAfter(existing.getCheckoutDate())) {
//		            return false;
//		        }
//		    }
//		    return true; // 沒有重疊

		return existingBookings.stream()
				.noneMatch(existingBooking -> bookingRequest.getCheckInDate().equals(existingBooking.getCheckInDate())
						|| bookingRequest.getCheckOutDate().isBefore(existingBooking.getCheckOutDate())
						|| bookingRequest.getCheckInDate().isAfter(existingBooking.getCheckInDate())
								&& bookingRequest.getCheckInDate().isBefore(existingBooking.getCheckOutDate())
						|| (bookingRequest.getCheckInDate().isBefore(existingBooking.getCheckInDate())

								&& bookingRequest.getCheckOutDate().equals(existingBooking.getCheckOutDate()))
						|| (bookingRequest.getCheckInDate().isBefore(existingBooking.getCheckInDate()))

								&& bookingRequest.getCheckOutDate().isAfter(existingBooking.getCheckOutDate())

						|| (bookingRequest.getCheckInDate().equals(existingBooking.getCheckOutDate()))
								&& bookingRequest.getCheckOutDate().equals(existingBooking.getCheckInDate())

						|| (bookingRequest.getCheckInDate().equals(existingBooking.getCheckOutDate()))
								&& bookingRequest.getCheckOutDate().equals(existingBooking.getCheckInDate())

				);
	}

}
