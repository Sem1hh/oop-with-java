/** 
* 
* @author Semih Öztürk semihozturq@gmail.com
* @since 24.04.2025
* <p> 
*  Kişilerin ömürlerini kontrol ettiğimiz sınıf
* </p> 
*/
package odev1;

public class Kisi {
    private String name;
    private int remainingLifeHours;

    public Kisi(String name, int remainingLifeHours) {
        this.name = name;
        this.remainingLifeHours = remainingLifeHours;
    }

    public void decreaseLife() {
        if (remainingLifeHours > 0) remainingLifeHours--;
    }

    public boolean isAlive() {
        return remainingLifeHours > 0;
    }

    public String getName() {
        return name;
    }

    public int getRemainingLifeHours() {
        return remainingLifeHours;
    }
}
