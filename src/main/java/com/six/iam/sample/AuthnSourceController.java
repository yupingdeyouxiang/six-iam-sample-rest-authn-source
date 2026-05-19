package com.six.iam.sample;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEDecrypter;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import com.six.iam.sample.entity.User;
import com.six.iam.sample.repo.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class AuthnSourceController {

    private String pemEncodedRSAPrivateKey = "-----BEGIN RSA PRIVATE KEY-----\n" +
            "MIIEogIBAAKCAQEAlHp2DGcPVhCYsr2L5B0bGmdTsubOTqct7mh2WNXlZeCJUyVb\n" +
            "QOfZO1hvucOGFpHJC9X+2a7O58gRV+CwUoFaEDUHOZ9sCsY/H+wSzHgom50ve18X\n" +
            "L7T/tM0wvXMbVpP3KPjNLSSIW2Qon9Zf5lUvBoG228xQN52uz4C1M4dZuLMQzymM\n" +
            "UkIksXnqCfollei3lZlgk024PkSHSyXVeEaJjeKnh2zt9OkPB2qpdFn/5D+GmijI\n" +
            "tFfJwxvXWEBQHoYvwChNwv+cEyebTunEpc9aig7gRnnE33FbdhMURUWhvzwkimhY\n" +
            "gkoZIiN9S+xaufFTI273CzrE1+tjYwe3qDTHIQIDAQABAoIBACaGWc/hA8EsgDpM\n" +
            "ZRo0lR42NijiqyAMT6Ye06o8IY/cATWiKTm/joVP7nlQKp/7hqM8DKqVqVjJd/qJ\n" +
            "saZOqrwuziec3k8zXhidy8ji2oJ59+J2a1E1EO3sGZvmXG8L6GLon2/5nSm9ZK8I\n" +
            "VAyzCIcTLAt+yUeM8dkkR5/NnDGIW3wgYzNu+3J0p5PNgY7c8rfnMI++Etle9L9+\n" +
            "rXPuGyfi2CyygVVUCc/En5mM5ake3Wv836eoUphyN1La0Iy4c1slIWJmKCwK3ffN\n" +
            "1NPDeHzVWhF/+YpKqKduLvGqjFZdWJ+c8fQNUG7MgrfwzHXT8SXyQoidCvLH8Knl\n" +
            "idDeyHMCgYEAyDtKBzI5UMMGVb/12sSbNyLPed8jkqCk7rHWtu8mZVuBQRwtdQPU\n" +
            "21W+IU9UsbBECJQ8JnLtt30D9ATk9f2Sn3KDPt27+z6SqJ0IWNmHE6Wy/mHRW0/8\n" +
            "Y8b60g5Y6N6fY+x/UHFBSYf+BIhQ+uO8rC2N9g4KZ1hrUUi3wXhZKocCgYEAvdUd\n" +
            "fQNlvZdMKFyUABRuot+fGc710J/cq/mlZjuR1ZDES11hNblwK3odc97jR0Mz06we\n" +
            "J5DObj9OcVJgTnnKPploj1P0ScXVxDfNy42HfvWN0DDhPmbUE8hQZmidAbqkKNmA\n" +
            "+p9jkbuJ8o0KWFZoGE1wclipNaDCEmvgXU5yoxcCgYAma3Ht5Y4n1/P8OiQTgQwD\n" +
            "TVOgH9e0h8x93HPFkCe+5QrtEloKjNyn5VDhFVa77YVwW/kaq4y/W2aJyPKh3LDo\n" +
            "lVFnm6Y5NC1x2wfB/KM1euLYeq5wJe3Yu1JfQc9/h0/wHW3kYobTdBuihQF80nve\n" +
            "UbNelh0a7VVSOHDB17TMOwKBgEiCg/4BczZE+WEdY6bYJx5tfm80P27N8VN7SzNO\n" +
            "o7jI0EHdTEliKLdisKdWxsesorpCr037oO45njPo/EJdgOQCYw8ESXZ4a9vEWQZc\n" +
            "bBoRn3abhR351x4rUJKdeQN1EElOM1cH1NeQo/OS7hWqA57szXvP4+pJGnhA3nWl\n" +
            "hmJHAoGAX+zNQXi2b1KC9CgG0MI8w2dV0uyht8dkqbWDH0ELFTL6Zda8W/0O747F\n" +
            "8/w6vpJPw7Mr0q/u3d9f+FAQ7j5wrnqg+6NGnyR7nxoJ+wRnYTDd6RrDhjG29e4x\n" +
            "kWLx6khBR+HXhZetbyA6c7snIHnWcQJUzE5NEgjgdI5mQgj9988=\n" +
            "-----END RSA PRIVATE KEY-----\n";

    private JWEDecrypter decrypter;

    @PostConstruct
    public void init() throws JOSEException {
        JWK jwk = JWK.parseFromPEMEncodedObjects(pemEncodedRSAPrivateKey);
        RSAKey rsaJWK = jwk.toRSAKey();
        decrypter = new RSADecrypter(rsaJWK.toRSAPrivateKey());
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepo;

    @RequestMapping(value = "/index", method = RequestMethod.GET)
    public @ResponseBody Map<String, String> index(HttpServletRequest request) {
        Map<String, String> map = new HashMap<>();
        map.put("hello", "world");
        return map;
    }

    @RequestMapping(value = "/authenticate", method = RequestMethod.POST)
    public @ResponseBody Map<String, String> authenticate(HttpServletRequest request,
                                                          @RequestParam(name = "appId") String appId,
                                                          @RequestParam(name = "action") String action,
                                                          @RequestParam(name = "encryptionKeyType") String encryptionKeyType,
                                                          @RequestParam(name = "jwt") String jwt) throws JsonProcessingException {
        Map<String, String> map = new HashMap<>();
        try {
            EncryptedJWT encryptedJWT = EncryptedJWT.parse(jwt);
            encryptedJWT.decrypt(decrypter);
            JWTClaimsSet claims = encryptedJWT.getJWTClaimsSet();
            String subject = claims.getSubject();
            System.out.println("subject: " + subject);
            Date expTime = claims.getExpirationTime();
            System.out.println("expTime: " + expTime);
            String payload = (String) claims.getClaim("payload");
            System.out.println("payload: " + payload);
            String username = "";
            String password = "";
            if (null != payload) {
                Map<String, Object> payloadMap = objectMapper.readValue(payload, Map.class);
                username = (String) payloadMap.get("username");
                password = (String) payloadMap.get("password");
            }
            Optional<User> userOptional = userRepo.findByUsernameAndPassword(username, password);
            if (!userOptional.isEmpty()) {
                map.put("status", "Ok");
                map.put("userId", userOptional.get().getId());
            } else {
                map.put("status", "NotFound");
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
        return map;
    }
}
