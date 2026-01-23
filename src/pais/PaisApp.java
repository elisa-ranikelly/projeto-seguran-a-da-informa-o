package pais;

import crypto.AssinaturaDigital;
import crypto.CriptoAssimetrica;
import crypto.CriptoSimetrica;
import util.ArquivoUtil;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyPair;
import java.security.SecureRandom;
import java.util.Base64;

public class PaisApp {

    public static void main(String[] args) throws Exception {

        String base = System.getProperty("user.dir") + "/dados/";

        //Ler arquivos recebidos (todos em Base64)
        byte[] boletimCriptografado =
                Base64.getDecoder().decode(
                        ArquivoUtil.lerArquivo(base + "boletim-luciana.bin")
                );

        byte[] chaveAESCriptografada =
                Base64.getDecoder().decode(
                        ArquivoUtil.lerArquivo(base + "chave-aes-luciana.bin")
                );

        byte[] ivBytes =
                Base64.getDecoder().decode(
                        ArquivoUtil.lerArquivo(base + "iv.txt")
                );

        String assinatura =
                ArquivoUtil.lerArquivo(base + "assinatura-luciana.txt");

        //Gerar as mesmas chaves que o EscolaApp (simulação acadêmica)
        // Usando seeds fixas para garantir chaves idênticas
        SecureRandom randomPais = SecureRandom.getInstance("SHA1PRNG");
        randomPais.setSeed(12345);
        KeyPair chavesPais = CriptoAssimetrica.geraParChaves(randomPais);
        
        SecureRandom randomEscola = SecureRandom.getInstance("SHA1PRNG");
        randomEscola.setSeed(67890);
        KeyPair chavesEscola = AssinaturaDigital.geraParChaves(randomEscola);

        //Descriptografar a chave AES com RSA
        String chaveAESBase64 =
                CriptoAssimetrica.decripta(
                        chaveAESCriptografada,
                        chavesPais.getPrivate()
                );

        byte[] chaveAESBytes =
                Base64.getDecoder().decode(chaveAESBase64);

        SecretKey chaveAES =
                new SecretKeySpec(chaveAESBytes, "AES");

        //Descriptografar o boletim com AES
        IvParameterSpec iv = new IvParameterSpec(ivBytes);

        String boletim =
                CriptoSimetrica.decripta(
                        boletimCriptografado,
                        chaveAES,
                        iv
                );

        //Validar assinatura digital
        boolean assinaturaValida =
                AssinaturaDigital.verificaSHA256RSA(
                        boletim.getBytes(),
                        assinatura,
                        chavesEscola.getPublic()
                );

        // Mostrar resultado
        if (assinaturaValida) {
            System.out.println(" Assinatura válida");
        } else {
            System.out.println(" Assinatura inválida");
        }

        System.out.println("\n Conteúdo final do boletim:");
        System.out.println(boletim);
    }
}