import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.time.*;

// run: java -cp lib/gson-2.15.0.jar src/Main.java

public void main(String args[]) {
    Brain b = new Brain();
    try {
        ArrayList<Item> final = b.brain(args);
    } catch (MenuException me) {
        IO.println(me.getMessage());
    }
}
