package busstation;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Класс, описывающий автобусный рейс в расписании.
 */
public class BusTrip {
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final String DELIMITER = ";";

    private String tripNumber;
    private String busType;
    private String destination;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    public BusTrip(String tripNumber, String busType, String destination,
                   LocalTime departureTime, LocalTime arrivalTime) {
        this.tripNumber = tripNumber;
        this.busType = busType;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public String getTripNumber() { return tripNumber; }
    public void setTripNumber(String tripNumber) { this.tripNumber = tripNumber; }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public String toFileLine() {
        return String.join(DELIMITER, tripNumber, busType, destination,
                departureTime.format(TIME_FORMATTER), arrivalTime.format(TIME_FORMATTER));
    }
}
