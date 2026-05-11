/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 26.04.2025
* <p> 
*  Uzay araçlarının imhası yolcuların ömürleri ve gezegene varış kontrolü yapılan sınıf
* </p> 
*/
package odev1;

import java.util.Iterator;
import java.util.List;

public class UzayAraci {
	private boolean arrivalProcessed = false;
    private String name, fromPlanet, toPlanet;
    private Zaman departureDate, arrivalDate;
    private int remainingHours;
    private List<Kisi> passengers;
    private boolean destroyed = false, departed = false, arrived = false;

    public UzayAraci(
        String name,
        String fromPlanet,
        String toPlanet,
        Zaman departureDate,
        int distanceHours,
        List<Kisi> passengers
    ) {
        this.name           = name;
        this.fromPlanet     = fromPlanet;
        this.toPlanet       = toPlanet;
        this.departureDate  = departureDate;
        this.remainingHours = distanceHours;
        this.passengers     = passengers;
    }

    // — Getter’lar —
    public String    getName()           { return name; }
    public String    getFromPlanet()     { return fromPlanet; }
    public String    getToPlanet()       { return toPlanet; }
    public Zaman     getDepartureDate()  { return departureDate; }
    public Zaman     getArrivalDate()    { return arrivalDate; }
    public int       getRemainingHours() { return remainingHours; }
    public boolean   isDestroyed()       { return destroyed; }
    public boolean   hasDeparted()       { return departed; }
    public boolean   hasArrived()        { return arrived; }
    public boolean isProcessedOnArrival() { return arrivalProcessed; }
    public void markArrivalProcessed() { this.arrivalProcessed = true; }
    public List<Kisi> getPassengers()    { return passengers; }

    /** Setter ekleniyor */
    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }

    public void setArrivalDate(Zaman arr) {
        this.arrivalDate = arr;
    }

    public void clearPassengers() {
        passengers.clear();
    }

    public void depart(Zaman actualTime, Zaman ignored) {
        this.departed     = true;
        this.departureDate = new Zaman(
            actualTime.getDay(),
            actualTime.getMonth(),
            actualTime.getYear(),
            actualTime.getHour(),
            actualTime.getHoursPerDay()
        );
    }

    /** Transit aşamada çağrılır: mesafe ve yolcu ömrü azalır, imha/varış kontrolü */
    public void travelOneHour() {
        if (!departed || destroyed || arrived) return;

        // 1) Mesafe azalt
        remainingHours--;

        // 2) Yolcuların ömrünü azalt, ölüleri çıkar
        Iterator<Kisi> it = passengers.iterator();
        while (it.hasNext()) {
            Kisi k = it.next();
            k.decreaseLife();
            if (!k.isAlive()) it.remove();
        }

        // 3) Transit sırasında yolcu kalmadıysa imha
        if (!arrived && passengers.isEmpty()) {
            destroyed = true;
            return;
        }

        // 4) Varış kontrolü
        if (remainingHours <= 0) {
            arrived = true;
        }
    }
}
