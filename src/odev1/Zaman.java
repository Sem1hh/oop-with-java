/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 24.04.2025
* <p> 
*  Gezegenlerin kendine göre olan bir gün içindeki saatine göre ve gerçekci ay ve saat kontrolü yapılan sınıf
* </p> 
*/
package odev1;

public class Zaman {
    private int day, month, year, hour;
    private final int hoursPerDay;

    public Zaman(int day, int month, int year, int hour, int hoursPerDay) {
        this.day          = day;
        this.month        = month;
        this.year         = year;
        this.hour         = hour;
        this.hoursPerDay  = hoursPerDay;
    }

    public static Zaman parse(String dateStr, int hoursPerDay) {
        String[] p = dateStr.split("\\.");
        return new Zaman(
            Integer.parseInt(p[0]),  // day
            Integer.parseInt(p[1]),  // month
            Integer.parseInt(p[2]),  // year
            0,                       // saat başlangıcı
            hoursPerDay
        );
    }

    public void advanceOneHour() {
        hour++;
        if (hour >= hoursPerDay) {
            hour = 0;
            advanceOneDay();
        }
    }

    private void advanceOneDay() {
        day++;
        int dim = daysInMonth(month, year);
        if (day > dim) {
            day = 1;
            month++;
            if (month > 12) {
                month = 1;
                year++;
            }
        }
    }

    private static int daysInMonth(int m, int y) {
        switch (m) {
            // 31 gün çeken aylar
            case  1: // Ocak
            case  3: // Mart
            case  5: // Mayıs
            case  7: // Temmuz
            case  8: // Ağustos
            case 10: // Ekim
            case 12: // Aralık
                return 31;
            // 30 gün çeken aylar
            case  4: // Nisan
            case  6: // Haziran
            case  9: // Eylül
            case 11: // Kasım
                return 30;
            // Şubat
            case  2:
                return isLeapYear(y) ? 29 : 28;
            default:
                throw new IllegalArgumentException("Geçersiz ay: " + m);
        }
    }

    private static boolean isLeapYear(int y) {
        // 4 yılda bir; 100'de değil; 400'de evet.
        if (y % 400 == 0) return true;
        if (y % 100 == 0) return false;
        return (y % 4 == 0);
    }

    // Getterlar
    public String   getDateString()   { return String.format("%d.%d.%d", day, month, year); }
    public String   getTimeString()   { return String.format("%02d:00", hour); }
    public int      getHoursPerDay()  { return hoursPerDay; }
    public int      getDay()          { return day; }
    public int      getMonth()        { return month; }
    public int      getYear()         { return year; }
    public int      getHour()         { return hour; }

    @Override
    public String toString() {
        return getDateString() + " " + getTimeString();
    }
}
