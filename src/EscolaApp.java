import crypto.AssinaturaDigital;
import crypto.CriptoAssimetrica;
import crypto.CriptoSimetrica;
import escola.Boletim;
import util.ArquivoUtil;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.IOException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class EscolaApp {

    public static void main(String[] args) throws Exception {

        // gera o boletim
        String boletimElisa = Boletim.gerarBoletimElisa();
        String boletimLuciana = Boletim.gerarBoletimLuciana();

        String base = System.getProperty("user.dir") + "/dados/";

        ArquivoUtil.escrever(base + "boletim-elisa.txt", boletimElisa);
        ArquivoUtil.escrever(base + "boletim-luciana.txt", boletimLuciana);

        SecretKey chaveAES = CriptoSimetrica.geraChave();
        IvParameterSpec iv = CriptoSimetrica.geraIv();

        KeyPair chavesPais = CriptoAssimetrica.geraParChaves();
        KeyPair chavesEscola = AssinaturaDigital.geraParChaves();


        // boletim elisa
        byte[] boletimElisaCriptografado =
                CriptoSimetrica.encripta(boletimElisa, chaveAES, iv);

        byte[] chaveAESCriptografada =
                CriptoAssimetrica.encripta(
                        Base64.getEncoder().encodeToString(chaveAES.getEncoded()),
                        chavesPais.getPublic()
                );

        String assinaturaElisa =
                AssinaturaDigital.assina(
                        boletimElisa.getBytes(),
                        chavesEscola.getPrivate()
                );

        ArquivoUtil.escrever(base + "boletim-elisa.bin",
                Base64.getEncoder().encodeToString(boletimElisaCriptografado)
        );

        ArquivoUtil.escrever(
                base + "chave-aes-elisa.bin",
                Base64.getEncoder().encodeToString(chaveAESCriptografada)
        );

        ArquivoUtil.escrever(
                base + "assinatura-elisa.txt",
                assinaturaElisa
        );

        // boletim Luciana
        byte[] boletimLucianaCriptografado =
                CriptoSimetrica.encripta(boletimLuciana, chaveAES, iv);

        String assinaturaLuciana =
                AssinaturaDigital.assina(
                        boletimLuciana.getBytes(),
                        chavesEscola.getPrivate()
                );

        ArquivoUtil.escrever(
                base + "boletim-luciana.bin",
                Base64.getEncoder().encodeToString(boletimLucianaCriptografado)
        );

        ArquivoUtil.escrever(
                base + "chave-aes-luciana.bin",
                Base64.getEncoder().encodeToString(chaveAESCriptografada)
        );

        ArquivoUtil.escrever(
                base + "assinatura-luciana.txt",
                assinaturaLuciana
        );

        ArquivoUtil.escrever(
                base + "iv.txt",
                Base64.getEncoder().encodeToString(iv.getIV())
        );

        System.out.println("Boletins enviados com segurança!");

    }
}
