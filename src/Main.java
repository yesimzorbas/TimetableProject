public class Main {

    public static void main(String[] args) {

        DataLoader dataLoader = new DataLoader();

        System.out.println("Courses loaded: "
                + dataLoader.loadCourses().size());
    }
}