import java.net.*; import java.net.http.*; import java.time.*; import java.util.*;
public class SyncBridge {
 public static String fetch(URI uri,String token) throws Exception {
 var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 for(int i=0;i<4;i++){var b=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).header("Accept","application/json"); if(!token.isBlank()) b.header("Authorization","Bearer "+token);
 var r=client.send(b.build(),HttpResponse.BodyHandlers.ofString()); if(r.statusCode()==200)return r.body(); if(r.statusCode()!=429 && r.statusCode()<500)throw new IllegalStateException("HTTP "+r.statusCode()); Thread.sleep(250L<<i);}
 throw new IllegalStateException("Retry budget exhausted");}
 public static void main(String[] args)throws Exception{if(args.length==0)throw new IllegalArgumentException("Supply API URL"); System.out.println(fetch(URI.create(args[0]),System.getenv().getOrDefault("API_TOKEN","")));}
}