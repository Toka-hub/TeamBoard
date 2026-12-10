const hibaDiv = document.getElementById("hiba");
const projektLista = document.getElementById("projektLista");
const feladatLista = document.getElementById("feladatLista");
const felhasznaloValaszto = document.getElementById("felhasznaloValaszto");
const kivalasztottProjektCim = document.getElementById("kivalasztottProjektCim");

let projektek = [];
let felhasznalok = [];
let kivalasztottProjektId = null;

const ALLAPOT_SORREND = ["TEENDO", "FOLYAMATBAN", "KESZ"];

function hibaTorles() {
  hibaDiv.textContent = "";
}

async function apiFetch(url, options = {}) {
  hibaTorles();
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;

  if (!res.ok) {
    hibaDiv.textContent = (data && data.hiba) || `Hiba (${res.status})`;
    throw new Error(hibaDiv.textContent);
  }
  return data;
}

function kovetkezoAllapot(aktualis) {
  const idx = ALLAPOT_SORREND.indexOf(aktualis);
  if (idx === -1) return "FOLYAMATBAN";
  return ALLAPOT_SORREND[(idx + 1) % ALLAPOT_SORREND.length];
}

function renderProjektek() {
  projektLista.innerHTML = "";
  projektek.forEach((p) => {
    const li = document.createElement("li");
    li.className = "projekt-elem" + (p.id === kivalasztottProjektId ? " kivalasztott" : "");
    li.textContent = `${p.nev} (#${p.id})`;
    li.onclick = () => projektKivalasztasa(p);
    projektLista.appendChild(li);
  });
}

function renderFelhasznalok() {
  felhasznaloValaszto.innerHTML = "";
  felhasznalok.forEach((f) => {
    const opt = document.createElement("option");
    opt.value = f.id;
    opt.textContent = f.nev;
    felhasznaloValaszto.appendChild(opt);
  });
}

async function projektKivalasztasa(projekt) {
  kivalasztottProjektId = projekt.id;
  kivalasztottProjektCim.textContent = `— ${projekt.nev}`;
  renderProjektek();
  await feladatokBetoltese();
}

async function feladatokBetoltese() {
  feladatLista.innerHTML = "";
  if (!kivalasztottProjektId) return;

  const feladatok = await apiFetch(`/api/projektek/${kivalasztottProjektId}/feladatok`);
  feladatok.forEach((feladat) => {
    const tr = document.createElement("tr");

    const cimTd = document.createElement("td");
    cimTd.textContent = feladat.cim;

    const allapotTd = document.createElement("td");
    allapotTd.textContent = feladat.allapot;

    const felelosTd = document.createElement("td");
    const select = document.createElement("select");

    const uresOpt = document.createElement("option");
    uresOpt.value = "";
    uresOpt.textContent = "-- nincs felelős --";
    select.appendChild(uresOpt);

    felhasznalok.forEach((f) => {
      const opt = document.createElement("option");
      opt.value = f.id;
      opt.textContent = f.nev;
      if (feladat.felelos && feladat.felelos.id === f.id) {
        opt.selected = true;
      }
      select.appendChild(opt);
    });

    select.onchange = async () => {
      if (!select.value) return;
      await apiFetch(`/api/feladatok/${feladat.id}/felelos`, {
        method: "PUT",
        body: JSON.stringify({ felhasznaloId: Number(select.value) }),
      });
      await feladatokBetoltese();
    };
    felelosTd.appendChild(select);

    const muveletTd = document.createElement("td");
    const allapotBtn = document.createElement("button");
    allapotBtn.type = "button";
    allapotBtn.textContent = "Következő állapot";
    allapotBtn.onclick = async () => {
      await apiFetch(`/api/feladatok/${feladat.id}/allapot`, {
        method: "PUT",
        body: JSON.stringify({ allapot: kovetkezoAllapot(feladat.allapot) }),
      });
      await feladatokBetoltese();
    };
    muveletTd.appendChild(allapotBtn);

    tr.append(cimTd, allapotTd, felelosTd, muveletTd);
    feladatLista.appendChild(tr);
  });
}

document.getElementById("projektLetrehozBtn").onclick = async () => {
  const input = document.getElementById("ujProjektNev");
  await apiFetch("/api/projektek", {
    method: "POST",
    body: JSON.stringify({ nev: input.value }),
  });
  input.value = "";
  await kezdetiAdatokBetoltese();
};

document.getElementById("felhasznaloLetrehozBtn").onclick = async () => {
  const nevInput = document.getElementById("ujFelhasznaloNev");
  const emailInput = document.getElementById("ujFelhasznaloEmail");
  await apiFetch("/api/felhasznalok", {
    method: "POST",
    body: JSON.stringify({ nev: nevInput.value, email: emailInput.value }),
  });
  nevInput.value = "";
  emailInput.value = "";
  felhasznalok = await apiFetch("/api/felhasznalok");
  renderFelhasznalok();
};

document.getElementById("tagHozzaadBtn").onclick = async () => {
  if (!kivalasztottProjektId) {
    hibaDiv.textContent = "Előbb válassz ki egy projektet.";
    return;
  }
  await apiFetch(`/api/projektek/${kivalasztottProjektId}/tagok`, {
    method: "POST",
    body: JSON.stringify({ felhasznaloId: Number(felhasznaloValaszto.value) }),
  });
};

document.getElementById("feladatLetrehozBtn").onclick = async () => {
  if (!kivalasztottProjektId) {
    hibaDiv.textContent = "Előbb válassz ki egy projektet.";
    return;
  }
  const cimInput = document.getElementById("ujFeladatCim");
  const leirasInput = document.getElementById("ujFeladatLeiras");
  await apiFetch(`/api/projektek/${kivalasztottProjektId}/feladatok`, {
    method: "POST",
    body: JSON.stringify({ cim: cimInput.value, leiras: leirasInput.value }),
  });
  cimInput.value = "";
  leirasInput.value = "";
  await feladatokBetoltese();
};

async function kezdetiAdatokBetoltese() {
  projektek = await apiFetch("/api/projektek");
  felhasznalok = await apiFetch("/api/felhasznalok");
  renderProjektek();
  renderFelhasznalok();
}

kezdetiAdatokBetoltese().catch(() => {});
