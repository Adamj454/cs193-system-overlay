import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;

public class Main {
    public static void main(String[] args) {
        SystemInfo systemInfo = new SystemInfo();
        GlobalMemory memory = systemInfo.getHardware().getMemory();
        long totalBytes = memory.getTotal();
        System.out.println("Total memory (bytes): " + totalBytes);
    }
}
