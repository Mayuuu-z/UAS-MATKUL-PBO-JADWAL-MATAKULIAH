import controller.JadwalController;
import java.nio.file.Path;
import model.FileJadwal;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView(System.in, System.out);
        FileJadwal file = new FileJadwal(Path.of("data", "jadwal.csv"));
        new JadwalController(view, file).mulai();
    }
}
