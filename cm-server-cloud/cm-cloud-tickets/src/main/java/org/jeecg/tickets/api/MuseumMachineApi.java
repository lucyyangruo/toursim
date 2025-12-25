package org.jeecg.tickets.api;


import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/iclock")
@RestController
public class MuseumMachineApi {
    private String data = "";
    public static final String AES256_KEY = "0223454789ABCDEA0123456789ABDDEF";
    @RequestMapping(value = "/cdata", produces = "application/push", method = RequestMethod.GET)
    public String cdata(String SN) {
        System.out.println("cdata MACHINE:" + SN);
        return "OK";
    }
    @RequestMapping(value = "/ping", produces = "application/push", method = RequestMethod.GET)
    public String ping(String SN) {
        System.out.println("ping MACHINE:" + SN);
        return "OK";
    }
    @RequestMapping(value = "/getrequest", produces = "application/push", method = RequestMethod.GET)
    public String getrequest(String SN) {
        System.out.println("getrequest MACHINE:" + SN);
        return "";
    }

    @RequestMapping(value = "/cdata", produces = "application/push", method = RequestMethod.POST)
    public String cdata(String SN, String table, @RequestBody String data) {
        System.out.println("cdata MACHINE:" + SN);
        System.out.println("cdata Table:" + table);
        switch (table) {
            case "transaction":{ //事件处理

            }
        }
        return "OK";
    }

    @RequestMapping(value = "/registry", produces = "application/push")
    public String registry(String SN, @RequestBody String data) {
        System.out.println("registry MACHINE:" + SN);
        System.out.println(data);
        return "RegistryCode=1";
    }

    @RequestMapping(value = "/push", produces = "application/push")
    public String push(String SN) {
        System.out.println("push MACHINE:" + SN);
        this.data = "ServerName=MuseumServer\nServerVersion=0.0.1\nRequestDelay=2\nQRCodeDecryptType=2\nQRCodeDecryptKey="+AES256_KEY+"\n";
        return data;
    }

}
