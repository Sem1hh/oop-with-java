/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 24.04.2025
* <p> 
*  Dosya okuma işlemlerinin kurallarını belirlediğimiz sınıf
* </p> 
*/ 
package odev1;

import java.io.*;
import java.util.*;

public class DosyaOkuma {

    public static List<Kisi> readKisiler(String path) throws IOException {
        List<Kisi> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("#");
                // p[0]=isim, p[2]=kalan ömür
                list.add(new Kisi(p[0], Integer.parseInt(p[2])));
            }
        }
        return list;
    }

    public static List<Gezegen> readGezegenler(String path) throws IOException {
        List<Gezegen> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("#");
                String name       = p[0];
                int    hoursPerDay= Integer.parseInt(p[1]);
                Zaman  lt         = Zaman.parse(p[2], hoursPerDay);
                list.add(new Gezegen(name, hoursPerDay, lt));
            }
        }
        return list;
    }

    /**
     * initialPassengers olarak Kisiler.txt'teki yolcuları alıyoruz.
     */
    public static List<UzayAraci> readAraclar(
            String path,
            Map<String,List<Kisi>> passengerMap,
            Map<String,Integer> planetHourMap
    ) throws IOException {
        List<UzayAraci> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int satirNo = 0;
            while ((line = br.readLine()) != null) {
                satirNo++;
                line = line.trim();
                // Boş satırları atla
                if (line.isEmpty()) continue;

                String[] p = line.split("#");
                // En az 5 parça yoksa uyar ve atla
                if (p.length < 5) {
                    System.err.printf(
                        "Uyarı: Araclar.txt satır %d bozuk, '%s'%n",
                        satirNo, line
                    );
                    continue;
                }

                String name        = p[0];
                String from        = p[1];
                String to          = p[2];
                String dateStr     = p[3];
                int    dist        = Integer.parseInt(p[4]);
                int    hoursPerDay = planetHourMap.getOrDefault(from, 24);
                Zaman departDate   = Zaman.parse(dateStr, hoursPerDay);

                List<Kisi> pass = new ArrayList<>(
                    passengerMap.getOrDefault(name, Collections.emptyList())
                );
                result.add(
                    new UzayAraci(name, from, to, departDate, dist, pass)
                );
            }
        }
        return result;
    }
}