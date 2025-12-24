public class Company {
  public static void main(String[] args) {
    CubbyHole cub=new CubbyHole();
    new Consumer(cub,1 ).start();
    new Producer(cub,1 ).start();
  }
}
