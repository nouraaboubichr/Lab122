import com.example.user.model.User;
import com.example.user.service.UserStore;
import com.example.product.model.Product;
import com.example.product.service.ProductStore;
import com.example.order.model.Order;
import com.example.order.service.OrderStore;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.NoSuchElementException;
import com.sun.net.httpserver.HttpServer;

public class LocalChecks {
    static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }
    static boolean exists(HttpClient client, String url) {
        try {
            return client.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(2)).GET().build(),
                HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
        } catch (Exception e) { throw new IllegalStateException("Upstream unavailable", e); }
    }
    public static void main(String[] args) throws Exception {
        UserStore users = new UserStore();
        ProductStore products = new ProductStore();
        OrderStore orders = new OrderStore();
        User u = users.create(new User(null, "Jean Dupont", "jean@example.com"));
        Product p = products.create(new Product(null, "Ordinateur Portable", 1200.00));
        System.out.println(u);
        check(u.id() == 1 && users.find(1).equals(u), "create and retrieve user");
        check(users.find(999) == null, "unknown user");
        System.out.println(p);
        check(p.id() == 1 && products.find(1).equals(p), "create and retrieve product");
        check(products.find(999) == null, "unknown product");
        var upstream = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        upstream.createContext("/api/users/", ex -> {
            long id=Long.parseLong(ex.getRequestURI().getPath().substring("/api/users/".length()));
            int status=users.find(id)==null?404:200; ex.sendResponseHeaders(status,-1);ex.close();
        });
        upstream.createContext("/api/products/", ex -> {
            long id=Long.parseLong(ex.getRequestURI().getPath().substring("/api/products/".length()));
            int status=products.find(id)==null?404:200; ex.sendResponseHeaders(status,-1);ex.close();
        });
        upstream.start();
        var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
        String base="http://127.0.0.1:"+upstream.getAddress().getPort();
        System.out.println("Local HTTP fixture: "+base+" (JDK, not Spring Boot)");
        try {
            Order order=orders.create(new Order(null,1L,1L,null),
                id -> exists(client,base+"/api/users/"+id), id -> exists(client,base+"/api/products/"+id));
            System.out.println(order);
            check(order.id()==1 && order.createdAt()!=null && order.userId()==1 && order.productId()==1,"order after HTTP validation");
            try {
                orders.create(new Order(null,1L,999L,null), id->exists(client,base+"/api/users/"+id), id->exists(client,base+"/api/products/"+id));
                throw new AssertionError("missing product accepted");
            } catch (NoSuchElementException e) { System.out.println("PASS: rejected order - "+e.getMessage()); }
        } finally {upstream.stop(0);}
        try {
            orders.create(new Order(null,1L,1L,null),id->exists(client,base+"/api/users/"+id),id->exists(client,base+"/api/products/"+id));
            throw new AssertionError("unavailable service accepted");
        } catch (IllegalStateException e) {System.out.println("PASS: rejected order - "+e.getMessage());}
        check(orders.list().size()==1,"failed orders do not get saved");
    }
}
