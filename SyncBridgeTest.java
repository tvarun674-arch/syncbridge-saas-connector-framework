import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;
public class SyncBridgeTest {
 public static void main(String[] args) throws Exception {
  var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  var calls=new AtomicInteger();
  server.createContext("/records",x->{try{
   int status=!"Bearer test-token".equals(x.getRequestHeaders().getFirst("Authorization"))?401:calls.incrementAndGet()==1?429:200;
   byte[] body="[]".getBytes(java.nio.charset.StandardCharsets.UTF_8);
   x.sendResponseHeaders(status,body.length);x.getResponseBody().write(body);
  }finally{x.close();}});
  server.start();
  try {
   var uri=URI.create("http://127.0.0.1:"+server.getAddress().getPort()+"/records");
   if(!"[]".equals(SyncBridge.fetch(uri,"test-token"))||calls.get()!=2)throw new AssertionError("Retry failed");
   try{SyncBridge.fetch(uri,"wrong");throw new AssertionError("Expected authentication failure");}catch(IllegalStateException expected){if(!expected.getMessage().contains("401"))throw expected;}
   System.out.println("Authentication and rate-limit regression passed");
  }finally{server.stop(0);}
 }
}
