// Comportamento visual e validação básica de campos vazios.
// A autenticação verdadeira acontece no backend (Spring Security).
(function () {
    'use strict';

    var formulario = document.getElementById('form-login');
    var campoEmail = document.getElementById('email');
    var campoSenha = document.getElementById('senha');
    var botaoAlternar = document.getElementById('alternar-senha');
    var areaMensagem = document.getElementById('mensagem-js');

    if (!formulario) {
        return;
    }

    function mostrarMensagem(texto) {
        areaMensagem.textContent = texto;
        areaMensagem.hidden = false;
    }

    function limparMensagem() {
        areaMensagem.textContent = '';
        areaMensagem.hidden = true;
    }

    function esconderMensagensDoServidor() {
        var alertas = document.querySelectorAll('.alerta:not(#mensagem-js)');
        for (var i = 0; i < alertas.length; i++) {
            alertas[i].hidden = true;
        }
    }

    botaoAlternar.addEventListener('click', function () {
        var visivel = campoSenha.type === 'text';
        campoSenha.type = visivel ? 'password' : 'text';
        botaoAlternar.textContent = visivel ? 'Mostrar' : 'Ocultar';
        botaoAlternar.setAttribute('aria-pressed', visivel ? 'false' : 'true');
    });

    formulario.addEventListener('submit', function (evento) {
        limparMensagem();
        campoEmail.removeAttribute('aria-invalid');
        campoSenha.removeAttribute('aria-invalid');

        var email = campoEmail.value.trim();
        var senha = campoSenha.value;

        if (email === '' || senha === '') {
            evento.preventDefault();
            esconderMensagensDoServidor();
            if (email === '') {
                campoEmail.setAttribute('aria-invalid', 'true');
            }
            if (senha === '') {
                campoSenha.setAttribute('aria-invalid', 'true');
            }
            mostrarMensagem('Preencha o e-mail e a senha para continuar.');
            (email === '' ? campoEmail : campoSenha).focus();
            return;
        }

        if (!campoEmail.validity.valid) {
            evento.preventDefault();
            esconderMensagensDoServidor();
            campoEmail.setAttribute('aria-invalid', 'true');
            mostrarMensagem('Informe um e-mail em formato válido.');
            campoEmail.focus();
        }
    });
})();
