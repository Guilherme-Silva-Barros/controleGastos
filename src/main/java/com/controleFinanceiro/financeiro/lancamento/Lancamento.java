package com.controleFinanceiro.financeiro.lancamento;

import com.controleFinanceiro.financeiro.categoria.Categoria;
import com.controleFinanceiro.financeiro.usuario.Usuario;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

@Entity
public class Lancamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) private Tipo tipo;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    @Enumerated(EnumType.STRING) private Repeticao repeticao;
    private int parcelas;
    private LocalDate dataFim;
    @Enumerated(EnumType.STRING) private FormaPagamento formaPagamento;
    @ManyToOne private Categoria categoria;
    @ManyToOne(optional = false) private Usuario usuario;

    protected Lancamento() {}

    public Lancamento(Tipo tipo, String descricao, BigDecimal valor, LocalDate data, Repeticao repeticao,
                      int parcelas, FormaPagamento formaPagamento, Categoria categoria, Usuario usuario) {
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.repeticao = repeticao;
        this.parcelas = repeticao == Repeticao.PARCELADO ? parcelas : 1;
        this.formaPagamento = formaPagamento;
        this.categoria = categoria;
        this.usuario = usuario;
    }

    public boolean ocorreEm(YearMonth mes) {
        long n = ChronoUnit.MONTHS.between(YearMonth.from(data), mes);
        if (n < 0) return false;
        return switch (repeticao) {
            case UNICO -> n == 0;
            case PARCELADO -> n < parcelas;
            case FIXO -> dataFim == null || !mes.isAfter(YearMonth.from(dataFim));
        };
    }

    public BigDecimal valorEm(YearMonth mes) {
        if (!ocorreEm(mes)) return BigDecimal.ZERO;
        if (repeticao != Repeticao.PARCELADO) return valor;
        BigDecimal parcela = valor.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN);
        boolean ultima = ChronoUnit.MONTHS.between(YearMonth.from(data), mes) == parcelas - 1;
        return ultima ? valor.subtract(parcela.multiply(BigDecimal.valueOf(parcelas - 1L))) : parcela;
    }

    public long numeroParcela(YearMonth mes) {
        return ChronoUnit.MONTHS.between(YearMonth.from(data), mes) + 1;
    }

    public void encerrarEm(YearMonth ultimoMes) { this.dataFim = ultimoMes.atEndOfMonth(); }

    public Long getId() { return id; }
    public Tipo getTipo() { return tipo; }
    public String getDescricao() { return descricao; }
    public LocalDate getData() { return data; }
    public Repeticao getRepeticao() { return repeticao; }
    public int getParcelas() { return parcelas; }
    public LocalDate getDataFim() { return dataFim; }
    public Categoria getCategoria() { return categoria; }
    public Usuario getUsuario() { return usuario; }






}
