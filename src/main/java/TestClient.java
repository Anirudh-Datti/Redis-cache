
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;


class TestClient {
    public void connect(Socket socket) throws IOException{
        int t = 1; // per client
        InputStream inputStream = socket.getInputStream();
        byte [] buffer = new byte[1024];
        while ( t-- > 0) {
            // System.out.println("thread running !");
            // socket.getOutputStream().write("*1\r\n$5\r\nMULTI\r\n".getBytes());
            // socket.getOutputStream().write("*2\r\n$4\r\nECHO\r\n$5\r\nhello\r\n".getBytes());
            // socket.getOutputStream().write("*3\r\n$3\r\nSET\r\n$4\r\nname\r\n$7\r\nAnirudh\r\n".getBytes());
            socket.getOutputStream().write("*5\r\n$3\r\nSET\r\n$4\r\nname\r\n$7\r\nAnirudh\r\n$2\r\nPX\r\n$1\r\n1\r\n".getBytes());

            // socket.getOutputStream().write("*2\r\n$4\r\nINCR\r\n$4\r\nname\r\n".getBytes());
            // socket.getOutputStream().write("*2\r\n$4\r\nINCR\r\n$1\r\n5\r\n".getBytes());
            // socket.getOutputStream().write("*2\r\n$3\r\nGET\r\n$1\r\n5\r\n".getBytes());
            socket.getOutputStream().write("*2\r\n$3\r\nGET\r\n$4\r\nname\r\n".getBytes());
            // socket.getOutputStream().write("*1\r\n$4\r\nEXEC\r\n".getBytes());
            System.out.println();


            



            // int bytesRead = inputStream.read(buffer);
            // System.out.println(new String(buffer, 0, bytesRead));
            
            // try {
            //     Thread.sleep(1000);
            // } catch (InterruptedException e) {
            //     e.printStackTrace();
            // }
            // socket.getOutputStream().write("*2\r\n$3\r\nGET\r\n$4\r\nname\r\n".getBytes());
            int bytesReads = inputStream.read(buffer);
            System.out.println(new String(buffer, 0, bytesReads));
        }
    }
    public static void main(String args[]) {
  
        TestClient testClient = new TestClient();
        try{
            int t = 1; // clients
            while (t-->0) {
                Runnable task  = () -> {
                    Socket socket = null;
                    try {
                        socket = new Socket("127.0.0.1", 6379);
                        testClient.connect(socket);
                    }catch (IOException e) {
                        System.out.println(e);
                    } finally {
                        try {
                            if (socket !=null) socket.close();
                        }catch (IOException e){
                            System.out.println(e);
                        }
                    }
                };
                Thread thread = new Thread(task);
                thread.start();
            }
        } catch (Exception e) {
            System.out.println(e);
        }

    }
}