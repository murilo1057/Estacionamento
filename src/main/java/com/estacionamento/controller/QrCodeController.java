package com.estacionamento.controller;

import com.estacionamento.exception.TicketNaoEncontradoException;
import com.estacionamento.service.TicketService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Imagem do QR Code exibido na página do ticket. O conteúdo é o link do próprio ticket. */
@RestController
public class QrCodeController {

    private final TicketService service;

    public QrCodeController(TicketService service) {
        this.service = service;
    }

    @GetMapping("/ticket/{codigo}/qrcode.png")
    public ResponseEntity<byte[]> qrCode(@PathVariable("codigo") String codigo)
            throws WriterException, IOException {
        String link;
        try {
            link = service.consultar(codigo).ticketUrl();
        } catch (TicketNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
        BitMatrix matriz = new QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 400, 400);
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matriz, "PNG", saida);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(saida.toByteArray());
    }
}
