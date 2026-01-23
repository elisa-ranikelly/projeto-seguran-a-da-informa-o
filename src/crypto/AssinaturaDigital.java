package crypto;

import java.security.*;
import java.util.Base64;

public class AssinaturaDigital {

    public static KeyPair geraParChaves() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(3072);
        return keyPairGenerator.generateKeyPair();
    }
    
    public static KeyPair geraParChaves(SecureRandom secureRandom) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(3072, secureRandom);
        return keyPairGenerator.generateKeyPair();
    }

    public static String assina(byte[] dados, PrivateKey chavePrivada) throws Exception {
        Signature assinatura = Signature.getInstance("SHA256withRSA");
        assinatura.initSign(chavePrivada);
        assinatura.update(dados);
        byte[] assinaturaBytes = assinatura.sign();
        return Base64.getEncoder().encodeToString(assinaturaBytes);
    }

    public static boolean verificaSHA256RSA(byte[] dados, String assinaturaBase64, PublicKey chavePublica) throws Exception {
        Signature assinatura = Signature.getInstance("SHA256withRSA");
        assinatura.initVerify(chavePublica);
        assinatura.update(dados);
        byte[] assinaturaBytes = Base64.getDecoder().decode(assinaturaBase64);
        return assinatura.verify(assinaturaBytes);
    }

    /*public static void main(String[] args) throws Exception {

        KeyPair parChaves = geraParChaves();
        KeyPair parChaves2 = geraParChaves();

        String mensagem = "Boletim escolar confidencial";

        String assinatura = assina(mensagem.getBytes(), parChaves.getPrivate());
        System.out.println("Assinatura gerada: " + assinatura);

        boolean assinaturaValida = verificaSHA256RSA(
                mensagem.getBytes(),
                assinatura,
                parChaves.getPublic());
        System.out.println("Assinatura válida com chave correta? " + assinaturaValida);

        boolean assinaturaInvalida = verificaSHA256RSA(
                mensagem.getBytes(),
                assinatura,
                parChaves2.getPublic()
        );
        System.out.println("Assinatura válida com chave errada? " + assinaturaInvalida);

    }*/
}
