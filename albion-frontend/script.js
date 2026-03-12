document.addEventListener("DOMContentLoaded", function() {
    const searchInput = document.getElementById('searchInput');
    const searchBtn = document.getElementById('searchBtn');
    const itemCards = document.querySelectorAll('.item-card');
    
    const resultSection = document.getElementById('result-section');
    const loading = document.getElementById('loading');
    const errorMsg = document.getElementById('error-msg');

    // Elementos do DOM para injetar os dados
    const resultTitle = document.getElementById('result-title');
    const buyCity = document.getElementById('buy-city');
    const buyPrice = document.getElementById('buy-price');
    const sellCity = document.getElementById('sell-city');
    const sellPrice = document.getElementById('sell-price');
    const profitValue = document.getElementById('profit-value');

    // 1. Função principal que vai na sua API Java
    async function analisarItem(itemId) {
        if (!itemId) return;

        // Limpa a tela e mostra o "Carregando"
        resultSection.classList.add('hidden');
        errorMsg.classList.add('hidden');
        loading.classList.remove('hidden');

        try {
            // Chama o seu Spring Boot
            const resposta = await fetch(`http://localhost:8080/mercado/${itemId}/analise`);
            
            if (!resposta.ok) throw new Error('Item não encontrado ou erro no servidor.');
            
            // Aqui o JS espera o Java responder. Mas como o Java lê da RAM, é quase instantâneo!
            const dados = await resposta.text(); 
            
            if(!dados) throw new Error('O Robô ainda não tem dados para este item.');

            const dadosJson = JSON.parse(dados);

            // Injeta os dados na tela
            resultTitle.textContent = `Análise: ${dadosJson.item}`;
            buyCity.textContent = dadosJson.cidadeCompra;
            buyPrice.textContent = `${dadosJson.precoCompra} 🪙`;
            sellCity.textContent = dadosJson.cidadeVenda;
            sellPrice.textContent = `${dadosJson.precoVenda} 🪙`;
            profitValue.textContent = `+ ${dadosJson.lucroEstimado} 🪙`;

            // Esconde o carregando e mostra o card lindo
            loading.classList.add('hidden');
            resultSection.classList.remove('hidden');

        } catch (erro) {
            console.error(erro);
            loading.classList.add('hidden');
            errorMsg.textContent = erro.message;
            errorMsg.classList.remove('hidden');
        }
    }

    // 2. Ouve o clique no botão de Pesquisar
    searchBtn.addEventListener('click', () => {
        const item = searchInput.value.trim().toUpperCase(); // Força ficar maiúsculo
        analisarItem(item);
    });

    // Permitir dar "Enter" na barra de pesquisa
    searchInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            const item = searchInput.value.trim().toUpperCase();
            analisarItem(item);
        }
    });

    // 3. Ouve os cliques nos "Cards" rápidos
    itemCards.forEach(card => {
        card.addEventListener('click', function() {
            const itemId = this.getAttribute('data-item'); // Pega o id escondido no HTML
            searchInput.value = itemId; // Atualiza a barra de pesquisa
            analisarItem(itemId); // Chama a função
        });
    });
});