import dev.phone.agn.Folder;

public class FolderTest {
    public static void main(String[] args) {
        String folder = "Documents/My Project";
        if (!folder.equals(Folder.checked(folder + "/"))) throw new AssertionError(folder);
        for (String path : new String[]{null, "", "/tmp", "../x", "a/../b", "a//b",
                "x/.", "a:b", "x\ny", "Android/DATA/app", "android/obb"}) {
            try {
                Folder.checked(path);
                throw new AssertionError("Accepted " + path);
            } catch (IllegalArgumentException expected) {
                // Invalid workspace.
            }
        }
    }
}
