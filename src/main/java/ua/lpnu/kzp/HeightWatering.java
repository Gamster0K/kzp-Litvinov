package ua.lpnu.kzp;

/**
 * Auxiliary record grouping plant height in centimeters and watering interval in days.
 *
 * @param heightCm plant height in centimeters
 * @param wateringDays watering interval in days
 */
public record HeightWatering(double heightCm, int wateringDays) {
}
