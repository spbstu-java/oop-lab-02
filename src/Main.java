import invoker.MethodInvoker;
import model.Example;

public class Main {
    public static void main(String[] args) {
        new MethodInvoker().invokeAnnotated(new Example());
    }
}
