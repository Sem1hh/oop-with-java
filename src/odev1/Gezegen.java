/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 24.04.2025
* <p> 
*  Gezegenlerde oturttuğumuz zaman ve tarih mekanizması ve nüfus işlemlerinin olduğu sınıf
* </p> 
*/
package odev1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Gezegen {
    private String name;
    private int hoursPerDay;
    private Zaman localTime;
    private List<Kisi> inhabitants = new ArrayList<>();

    public Gezegen(String name, int hoursPerDay, Zaman localTime) {
        this.name        = name;
        this.hoursPerDay = hoursPerDay;
        this.localTime   = localTime;
    }

    // — Getter’lar —
    public String getName() {
        return name;
    }

    public int getHoursPerDay() {
        return hoursPerDay;
    }

    public Zaman getLocalTime() {
        return localTime;
    }

    /** Dinamik boarding için Simulasyon’un kopyalayacağı liste */
    public List<Kisi> getInhabitants() {
        return inhabitants;
    }

    /** Gezegenin gününü ve saatini bir saat ileri taşır */
    public void advanceOneHour() {
        localTime.advanceOneHour();
    }

    /** Gezegendeki herkesin kalan ömrünü bir saat azaltır */
    public void decreaseInhabitantsLife() {
        for (Kisi k : inhabitants) {
            k.decreaseLife();
        }
    }

    /** Ömrü dolan kişileri nüfustan çıkarır */
    public void removeDead() {
        Iterator<Kisi> it = inhabitants.iterator();
        while (it.hasNext()) {
            if (!it.next().isAlive()) {
                it.remove();
            }
        }
    }

    /** Gemiden inen yolcuları nüfusa ekler */
    public void disembark(List<Kisi> newcomers) {
        inhabitants.addAll(newcomers);
    }

    /** Gemiden yolcular kalkarken onları nüfustan çıkarır */
    public void removePassengers(List<Kisi> leavers) {
        inhabitants.removeAll(leavers);
    }

    /** Şu anki nüfusu döner */
    public int getPopulation() {
        return inhabitants.size();
    }

    /** Konsol çıktısı için tek satırlık durum metni */
    public String getStatus() {
        return String.format(
            "Gezegen: %s   Tarih: %s   Saat: %s   Nüfus: %d",
            name,
            localTime.getDateString(),
            localTime.getTimeString(),
            getPopulation()
        );
    }
}
