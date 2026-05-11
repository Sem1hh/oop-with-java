/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 26.04.2025
* <p> 
*  Projede istenen tüm kontrollerin yapıldığı ve istenen çıktının verildiği main sınıf
* </p> 
*/
package odev1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.*;

public class Simulasyon {
    private static Map<String,Integer> gezegenSaatHaritasi;
    private static Map<String,Gezegen>  gezegenHaritasi;

    public static void main(String[] args) throws Exception {
        System.out.println("Simülasyon başladı!");

        // ——— Çalışma dizininden mi yoksa dist/ altından mı okunacağını tespit et ———
        String baseDir;
        if (new File("Kisiler.txt").exists()) {
            baseDir = "";
        } else if (new File("dist" + File.separator + "Kisiler.txt").exists()) {
            baseDir = "dist" + File.separator;
        } else {
            throw new FileNotFoundException(
                "Kisiler.txt dosyası bulunamadı (./ veya ./dist/ içinde)."
            );
        }
        System.out.println("Veri dosyaları okunuyor: " + (baseDir.isEmpty() ? "./" : baseDir));

        // 1) Kisiler.txt oku → gemi bazlı yolcular
        Map<String,List<Kisi>> yolcuHaritasi = new HashMap<>();
        try (BufferedReader oku = new BufferedReader(
                 new FileReader(baseDir + "Kisiler.txt")
             )) {
            String satir;
            while ((satir = oku.readLine()) != null) {
                String[] parcala = satir.split("#");
                yolcuHaritasi
                  .computeIfAbsent(parcala[3], k -> new ArrayList<>())
                  .add(new Kisi(parcala[0], Integer.parseInt(parcala[2])));
            }
        }

        // 2) Gezegenler.txt oku
        List<Gezegen> gezegenler = DosyaOkuma.readGezegenler(
            baseDir + "Gezegenler.txt"
        );
        gezegenHaritasi     = new HashMap<>();
        gezegenSaatHaritasi = new HashMap<>();
        for (Gezegen gezegen : gezegenler) {
            gezegenHaritasi.put(gezegen.getName(), gezegen);
            gezegenSaatHaritasi.put(
                gezegen.getName(), gezegen.getHoursPerDay()
            );
        }

        // 3) Araclar.txt oku
        List<UzayAraci> gemiler = DosyaOkuma.readAraclar(
            baseDir + "Araclar.txt",
            yolcuHaritasi,
            gezegenSaatHaritasi
        );

        // 4) Başlangıçta kalkmamış gemilerin yolcularını gezegene ekle
        for (UzayAraci gemi : gemiler) {
            if (!gemi.hasDeparted()) {
                gezegenHaritasi.get(gemi.getFromPlanet())
                               .disembark(new ArrayList<>(gemi.getPassengers()));
            }
        }

        // 5) Tahmini varış tarihleri
        Map<String,Zaman> baslangicZamanlari = new HashMap<>();
        for (Gezegen gezegen : gezegenler) {
            Zaman yerel = gezegen.getLocalTime();
            baslangicZamanlari.put(
                gezegen.getName(),
                new Zaman(
                    yerel.getDay(),
                    yerel.getMonth(),
                    yerel.getYear(),
                    yerel.getHour(),
                    yerel.getHoursPerDay()
                )
            );
        }
        for (UzayAraci gemi : gemiler) {
            Zaman oriZaman    = baslangicZamanlari.get(gemi.getFromPlanet());
            Zaman depZamani   = gemi.getDepartureDate();
            int    bekleme    = 0;
            Zaman geciciZaman = new Zaman(
                oriZaman.getDay(),
                oriZaman.getMonth(),
                oriZaman.getYear(),
                oriZaman.getHour(),
                oriZaman.getHoursPerDay()
            );
            while (!geciciZaman.getDateString().equals(depZamani.getDateString())
                   || !geciciZaman.getTimeString().equals(depZamani.getTimeString())) {
                geciciZaman.advanceOneHour();
                bekleme++;
            }
            int toplamSaat     = bekleme + gemi.getRemainingHours();
            Zaman hedefZaman   = baslangicZamanlari.get(gemi.getToPlanet());
            Zaman varisZamani  = new Zaman(
                hedefZaman.getDay(),
                hedefZaman.getMonth(),
                hedefZaman.getYear(),
                hedefZaman.getHour(),
                hedefZaman.getHoursPerDay()
            );
            for (int i = 0; i < Math.max(0, toplamSaat); i++) {
                varisZamani.advanceOneHour();
            }
            gemi.setArrivalDate(varisZamani);
        }

        // 6) Simülasyon döngüsü
        int gecenSaat = 0;
        while (gemiler.stream().anyMatch(g -> !g.hasArrived() && !g.isDestroyed())) {
            clearScreen();
            printPlanets(gezegenler, gemiler);
            printShips(gemiler);

            // A) Kalkış vakti: depart et + gezegen nüfusundan düş
            for (UzayAraci gemi : gemiler) {
                if (!gemi.hasDeparted() && !gemi.isDestroyed()) {
                    Gezegen kalkisGezegeni =
                        gezegenHaritasi.get(gemi.getFromPlanet());
                    if (kalkisGezegeni.getLocalTime()
                          .getDateString()
                          .equals(gemi.getDepartureDate().getDateString())) {
                        kalkisGezegeni
                          .removePassengers(gemi.getPassengers());
                        gemi.depart(kalkisGezegeni.getLocalTime(), null);
                    }
                }
            }

            // B) Transit aşaması: 1 saat yolculuk et
            for (UzayAraci gemi : gemiler) {
                if (gemi.hasDeparted()
                    && !gemi.isDestroyed()
                    && !gemi.hasArrived()) {
                    gemi.travelOneHour();
                }
            }

            // C) Varış vakti: indiğinde gezegen nüfusuna ekle
            for (UzayAraci gemi : gemiler) {
                if (gemi.hasArrived()
                    && !gemi.isDestroyed()
                    && !gemi.isProcessedOnArrival()) {
                    gezegenHaritasi
                      .get(gemi.getToPlanet())
                      .disembark(new ArrayList<>(gemi.getPassengers()));
                    gemi.markArrivalProcessed();
                }
            }

            // D) Gezegenlerde 1 saat ilerle: yaşam azalır, ölüler temizlenir
            for (Gezegen gezegen : gezegenler) {
                gezegen.advanceOneHour();
                gezegen.decreaseInhabitantsLife();
                gezegen.removeDead();
            }

            // E) Gemideki yolcuların ömrünü kontrol et; hepsi ölürse imha et
            for (UzayAraci gemi : gemiler) {
                if (!gemi.isDestroyed()) {
                    List<Kisi> ps = gemi.getPassengers();
                    ps.removeIf(k -> !k.isAlive());
                    if (ps.isEmpty()) {
                        gemi.setDestroyed(true);
                    }
                }
            }

            gecenSaat++;
        }

        // 7) Final çıktı + toplam geçen saat
        clearScreen();
        printPlanets(gezegenler, gemiler);
        printShips(gemiler);
        System.out.printf("Toplam geçen saat: %d%n", gecenSaat - 1);
        System.out.println("Simülasyon tamamlandı.");
    }
    private static void printPlanets(List<Gezegen> gezegenler, List<UzayAraci> gemiler) {
        System.out.print("Gezegenler:");
        for (Gezegen gezegen : gezegenler) {
            System.out.printf("%15s", "--- " + gezegen.getName() + " ---");
        }
        System.out.println();
        System.out.print("Tarih:   ");
        for (Gezegen gezegen : gezegenler) {
            System.out.printf("%15s", gezegen.getLocalTime().getDateString());
        }
        System.out.println();
        System.out.print("Saat:    ");
        for (Gezegen gezegen : gezegenler) {
            System.out.printf("%15s", gezegen.getLocalTime().getTimeString());
        }
        System.out.println();
        System.out.print("Nüfus:   ");
        for (Gezegen gezegen : gezegenler) {
            System.out.printf("%15d", gezegen.getPopulation());
        }
        System.out.println("\n");
    }

    private static void printShips(List<UzayAraci> gemiler) {
        System.out.println("Uzay Araçları:");
        System.out.printf(
            "%-8s %-8s %-8s %-8s %-10s %-20s%n",
            "Araç","Durum","Çıkış","Varış","KalanSaat","TahminiVarış"
        );
        for (UzayAraci gemi : gemiler) {
            String durum = gemi.isDestroyed()  ? "IMHA"
                         : gemi.hasArrived()   ? "Varışta"
                         : gemi.hasDeparted()  ? "Yolda"
                                               : "Bekliyor";
            String kalan = gemi.isDestroyed() ? "--"
                         : String.valueOf(gemi.getRemainingHours());
            String varis = (gemi.isDestroyed() || gemi.getArrivalDate()==null)
                         ? "--"
                         : gemi.getArrivalDate().getDateString()
                           + " " + gemi.getArrivalDate().getTimeString();
            System.out.printf(
                "%-8s %-8s %-8s %-8s %-10s %-20s%n",
                gemi.getName(), durum,
                gemi.getFromPlanet(), gemi.getToPlanet(),
                kalan, varis
            );
        }
        System.out.println();
    }

    private static void clearScreen() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            try {
                // Windows CMD altında cls çalıştır ve tamamlanmasını bekle
                new ProcessBuilder("cmd", "/c", "cls")
                    .inheritIO()
                    .start()
                    .waitFor();
            } catch (Exception e) {
                // Başarısız olursa sessizce geç
            }
        }
        
    }


}
