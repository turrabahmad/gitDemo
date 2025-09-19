package vfsbot;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.support.ui.ExpectedConditions;
import javax.mail.*;
import javax.mail.search.FlagTerm;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.time.Duration;

public class VFSBot {

    private static WebDriver driver;
    private static String email = "your-email@gmail.com";
    private static String password = "your-password";  // Regular Gmail password for login (not app password)
    private static String captchaApiKey = "your-2captcha-api-key";
    private static String url = "https://your-vfs-site.com";
    private static String otp = "";
    
    public static void main(String[] args) {
        // Setup WebDriver
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();  // Create the WebDriver instance

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        
        // Start bot process
        loginToVFS();
        bookAppointment();
    }
    
    private static void loginToVFS() {
        driver.get(url);
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        
        System.out.println("Please solve the CAPTCHA manually.");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(), 'Sign In')]"))).click();
        
        System.out.println("Waiting for login...");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[contains(text(),'Start New Booking')]")));
        
        System.out.println("Logged in successfully!");
    }
    
    private static void bookAppointment() {
        try {
        	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            
            // Start the booking process
            driver.findElement(By.xpath("//button[contains(text(),'Start New Booking')]")).click();
            System.out.println("Booking started.");
            
            // Select the application center
            driver.findElement(By.id("mat-select-0")).click();
            driver.findElement(By.xpath("//span[contains(text(),'Your Centre Name')]")).click();
            
            // Select visa category
            driver.findElement(By.id("mat-select-2")).click();
            driver.findElement(By.xpath("//span[contains(text(),'Visa Category')]")).click();
            
            // Select sub-category
            driver.findElement(By.id("mat-select-4")).click();
            driver.findElement(By.xpath("//span[contains(text(),'Visa Sub-Category')]")).click();
            
            // Check if appointments are available
            if (driver.getPageSource().contains("No appointment slots")) {
                System.out.println("No available slots.");
                return;
            } else {
                System.out.println("Appointment slots available!");
            }
            
            // Fill out the form
            driver.findElement(By.id("mat-input-2")).sendKeys("First Name");
            driver.findElement(By.id("mat-input-3")).sendKeys("Last Name");
            driver.findElement(By.id("mat-input-4")).sendKeys("Date of Birth");
            driver.findElement(By.id("mat-input-5")).sendKeys("Passport Number");
            
            // Select gender
            driver.findElement(By.id("mat-radio-2")).click();
            
            driver.findElement(By.xpath("//button[contains(text(),'Next')]")).click();
            
            // Wait for OTP input and get it from email
            otp = fetchOTPFromGmail();
            System.out.println("OTP: " + otp);
            
            // Enter OTP
            driver.findElement(By.id("otp_input")).sendKeys(otp);
            driver.findElement(By.xpath("//button[contains(text(),'Submit')]")).click();
            
            System.out.println("Appointment booked successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static String fetchOTPFromGmail() {
        String otp = "";
        try {
            // Connect to Gmail
            Properties properties = new Properties();
            properties.put("mail.imap.host", "imap.gmail.com");
            properties.put("mail.imap.port", "993");
            properties.put("mail.imap.ssl.enable", "true");
            
            Session session = Session.getDefaultInstance(properties);
            Store store = session.getStore("imap");
            store.connect("imap.gmail.com", email, "your-app-password");  // Use your generated app password here
            
            // Open inbox folder
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);
            
            // Search for OTP email (ensure to refine this based on OTP email subject or content)
            Message[] messages = inbox.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
            
            // Get OTP from the latest unread email
            for (Message message : messages) {
                String content = message.getContent().toString();
                if (content.contains("Your OTP is")) {
                    otp = content.split("Your OTP is ")[1].split("\b+")[0];
                    break;
                }
            }
            inbox.close(false);
            store.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return otp;
    }
}
