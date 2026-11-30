// The whole wiki runs from data/wiki.js, which tools/wiki/build.py puts together.
const $ = s => document.querySelector(s);
const W = window.WIKI;

const SHEETS = W.sheets; // sheet name -> [width, height]

// category id -> [nav section, english, vietnamese]
const CATS = {
	basics: ['start', 'Game basics', 'Cơ bản'],
	opd: ['start', 'New in Orange PD', 'Mới trong Orange PD'],
	heroes: ['start', 'Heroes', 'Nhân vật'],
	regions: ['world', 'Regions', 'Các khu vực'],
	enemies: ['world', 'Enemies', 'Kẻ địch'],
	bosses: ['world', 'Bosses', 'Trùm'],
	npcs: ['world', 'NPCs and allies', 'NPC và đồng minh'],
	traps: ['world', 'Traps', 'Bẫy'],
	buffs: ['world', 'Buffs and debuffs', 'Hiệu ứng'],
	weapons: ['gear', 'Melee weapons', 'Vũ khí cận chiến'],
	thrown: ['gear', 'Thrown weapons', 'Vũ khí ném'],
	armor: ['gear', 'Armor', 'Áo giáp'],
	enchants: ['gear', 'Enchants and glyphs', 'Phù phép và ấn giáp'],
	wands: ['gear', 'Wands', 'Đũa phép'],
	rings: ['gear', 'Rings', 'Nhẫn'],
	artifacts: ['gear', 'Artifacts', 'Cổ vật'],
	trinkets: ['gear', 'Trinkets', 'Trang sức phụ'],
	potions: ['use', 'Potions and brews', 'Thuốc'],
	scrolls: ['use', 'Scrolls, stones, spells', 'Cuộn giấy, đá, phép'],
	plants: ['use', 'Seeds and plants', 'Hạt giống và cây'],
	food: ['use', 'Food', 'Thức ăn'],
	bombs: ['use', 'Bombs', 'Bom'],
	items: ['use', 'Other items', 'Vật phẩm khác'],
};
const SECTIONS = { start: ['Start here', 'Bắt đầu'], world: ['The dungeon', 'Hầm ngục'], gear: ['Equipment', 'Trang bị'], use: ['Items', 'Vật phẩm'] };

const GROUP_CAT = {
	HEROES: 'heroes', SUBCLASSES: 'heroes', MELEE_WEAPONS: 'weapons', THROWN_WEAPONS: 'thrown', TIPPED_DARTS: 'thrown',
	ARMOR: 'armor', ENCHANTMENTS: 'enchants', GLYPHS: 'enchants', WANDS: 'wands', RINGS: 'rings', ARTIFACTS: 'artifacts',
	TRINKETS: 'trinkets', POTIONS: 'potions', EXOTIC_POTIONS: 'potions', BREWS_ELIXIRS: 'potions', SCROLLS: 'scrolls',
	EXOTIC_SCROLLS: 'scrolls', STONES: 'scrolls', SPELLS: 'scrolls', SEEDS: 'plants', PLANT: 'plants', FOOD: 'food',
	BOMBS: 'bombs', MISC_EQUIPMENT: 'items', MISC_CONSUMABLES: 'items', REGIONAL: 'enemies', UNIVERSAL: 'enemies',
	RARE: 'enemies', BOSSES: 'bosses', NEUTRAL: 'npcs', ALLY: 'npcs', QUEST: 'npcs', TRAP: 'traps',
};

const UI = {
	en: {
		search: 'Search items, enemies, mechanics...', none: 'Nothing found', home: 'Home', contents: 'Contents',
		tagline: 'Items, enemies and mechanics of Orange Pixel Dungeon, including what it keeps from Shattered Pixel Dungeon.',
		talents: 'Talents', tier: 'Tier', points: 'points', abilities: 'Armor abilities', subclasses: 'Subclasses', drops: 'Drops', ability: 'Trick',
		missing: 'Page not found', nopage: 'No detailed page for this yet.',
		foot: 'Fan wiki. Orange Pixel Dungeon is based on Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou. Game art and text are GPL-3.0.',
		scaled: 'Some combat stats are not fixed numbers. See the details below.',
		history: 'Patch history', kinds: { new: 'New', change: 'Change', buff: 'Buff', nerf: 'Nerf', fix: 'Bug fix' },
		stats: { tier: 'Tier', health: 'HP', armor: 'Armor', accuracy: 'Accuracy', evasion: 'Evasion', damage: 'Damage', per_level: 'Per upgrade (min / max)', blocks: 'Blocks', strength: 'Strength needed', delay: 'Attack time', reach: 'Reach', speed: 'Speed', xp: 'EXP', max_level: 'EXP Cap' },
		props: 'Properties',
		prop: { BOSS: 'Boss', MINIBOSS: 'Miniboss', BOSS_MINION: 'Boss minion', UNDEAD: 'Undead', DEMONIC: 'Demonic', INORGANIC: 'Inorganic', FIERY: 'Fiery', ICY: 'Icy', ACIDIC: 'Acidic', ELECTRIC: 'Electric', LARGE: 'Large', IMMOVABLE: 'Immovable', STATIC: 'Static', OBJECT: 'Object' },
	},
	vi: {
		search: 'Tìm vật phẩm, kẻ địch, cơ chế...', none: 'Không tìm thấy gì', home: 'Trang chủ', contents: 'Mục lục',
		tagline: 'Vật phẩm, kẻ địch và cơ chế của Orange Pixel Dungeon, gồm cả những gì giữ lại từ Shattered Pixel Dungeon.',
		talents: 'Thiên phú', tier: 'Bậc', points: 'điểm', abilities: 'Kỹ năng giáp', subclasses: 'Chuyên chức', drops: 'Rơi đồ', ability: 'Đặc điểm',
		missing: 'Không tìm thấy trang', nopage: 'Chưa có trang chi tiết cho mục này.',
		foot: 'Wiki của người hâm mộ. Orange Pixel Dungeon dựa trên Shattered Pixel Dungeon của Evan Debenham, dựa trên Pixel Dungeon của Watabou. Hình ảnh và chữ trong game theo giấy phép GPL-3.0.',
		scaled: 'Một số chỉ số chiến đấu không cố định. Xem chi tiết bên dưới.',
		history: 'Lịch sử cập nhật', kinds: { new: 'Mới', change: 'Thay đổi', buff: 'Tăng sức mạnh', nerf: 'Giảm sức mạnh', fix: 'Sửa lỗi' },
		stats: { tier: 'Bậc', health: 'Sinh lực', armor: 'Giáp', accuracy: 'Độ chính xác', evasion: 'Né tránh', damage: 'Sát thương', per_level: 'Mỗi cấp (tối thiểu / tối đa)', blocks: 'Chặn', strength: 'Sức mạnh cần', delay: 'Thời gian đánh', reach: 'Tầm đánh', speed: 'Tốc độ', xp: 'Kinh nghiệm', max_level: 'Giới hạn cấp nhận EXP' },
		props: 'Thuộc tính',
		prop: { BOSS: 'Trùm', MINIBOSS: 'Trùm phụ', BOSS_MINION: 'Tay sai của trùm', UNDEAD: 'Xác sống', DEMONIC: 'Ác quỷ', INORGANIC: 'Vô cơ', FIERY: 'Lửa', ICY: 'Băng', ACIDIC: 'Axit', ELECTRIC: 'Điện', LARGE: 'To lớn', IMMOVABLE: 'Không thể bị đẩy', STATIC: 'Đứng yên', OBJECT: 'Vật thể' },
	},
};

const store = {
	get(k) { try { return localStorage.getItem(k); } catch { return null; } },
	set(k, v) { try { localStorage.setItem(k, v); } catch {} },
};

let lang = store.get('lang') || ((navigator.language || '').startsWith('vi') ? 'vi' : 'en');
const t = () => UI[lang];
const catName = c => CATS[c] ? CATS[c][lang === 'en' ? 1 : 2] : c;
const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
// search ignores accents, so "kiem" finds "kiếm"
const fold = s => s.normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/đ/gi, 'd').toLowerCase();
// the game marks highlights with _underscores_
const gameText = s => esc(s).replace(/_([^_]+)_/g, '<b>$1</b>').replace(/\n/g, '<br>');

const entries = {};
for (const e of W.entries) entries[e.id] = e;

// every page: things from the game, plus topic pages that only have an article
let pages = {};
let index = [];
function collect() {
	pages = {};
	for (const e of W.entries) {
		const own = (W.pages[lang][e.id] || {});
		pages[e.id] = { id: e.id, title: (e[lang] || e.en).name, cat: own.category || GROUP_CAT[e.group] || 'items', entry: e, body: own.body || '' };
	}
	for (const [id, p] of Object.entries(W.pages[lang])) {
		if (!pages[id]) pages[id] = { id, title: p.title, cat: p.category, body: p.body, art: entries[p.art] };
	}
	pages['patch-history'] = { id: 'patch-history', title: t().history, cat: 'opd', body: '', art: entries.MagicOrange };
	index = Object.values(pages).map(p => {
		const e = p.entry;
		const desc = e ? (e[lang] || e.en).desc : '';
		const talents = e ? (e['talents_' + lang] || []).map(x => x.name + ' ' + x.desc).join(' ') : '';
		const text = (p.body.replace(/\[\[([^\]|\\]+)\\?\|?([^\]]*)\]\]/g, (m, a, b) => b || (pages[a] || {}).title || a) + ' ' + desc + ' ' + talents).replace(/[#*_`|>]/g, ' ').replace(/\s+/g, ' ');
		// names in the other language are searchable too
		const names = e ? [e.en.name, e.vi && e.vi.name].join(' ') : [W.pages.en[p.id], W.pages.vi[p.id]].map(x => x ? x.title : '').join(' ');
		return { p, title: fold(p.title), names: fold(names), text, folded: fold(text) };
	});
}

function find(q) {
	const words = fold(q).split(/\s+/).filter(Boolean);
	if (!words.length) return [];
	const hits = [];
	for (const x of index) {
		if (!words.every(w => x.names.includes(w) || x.folded.includes(w))) continue;
		const whole = words.join(' ');
		let score = x.title === whole ? 100 : x.title.startsWith(whole) ? 60 : x.title.includes(whole) ? 40 : 0;
		for (const w of words) score += x.names.includes(w) ? 10 : 1;
		hits.push({ x, score, word: words[0] });
	}
	return hits.sort((a, b) => b.score - a.score || a.x.p.title.localeCompare(b.x.p.title));
}

function icon(e, box) {
	if (!e || !e.icon) return '';
	const [x, y, w, h] = e.icon;
	const [sw, sh] = SHEETS[e.sheet];
	// whole number scales keep the pixels square
	const k = Math.max(1, Math.floor(box / Math.max(w, h)));
	const k2 = Math.max(w, h) > box ? box / Math.max(w, h) : k;
	return `<span class="icon" style="width:${w * k2}px;height:${h * k2}px;background-image:url('img/${e.sheet}');background-position:${-x * k2}px ${-y * k2}px;background-size:${sw * k2}px ${sh * k2}px${e.glow ? `;filter:drop-shadow(0 0 2px ${e.glow}) drop-shadow(0 0 3px ${e.glow})` : ''}"></span>`;
}

const link = id => '#/' + encodeURIComponent(id);

function card(p) {
	return `<a class="card" href="${link(p.id)}"><span class="iconbox">${icon(p.entry || p.art, 32)}</span><span>${esc(p.title)}<small>${esc(catName(p.cat))}</small></span></a>`;
}

function markdown(body) {
	const linked = body.replace(/\[\[([^\]|\\]+)(?:\\?\|([^\]]+))?\]\]/g, (m, id, label) =>
		pages[id] ? `[${label || pages[id].title}](${link(id)})` : (label || id));
	return marked.parse(linked);
}

function talentList(list) {
	let out = '', tier = 0;
	for (const x of list || []) {
		if (x.tier !== tier) { tier = x.tier; out += `<h3>${t().tier} ${tier}</h3>`; }
		out += `<div class="talent"><b>${esc(x.name)}</b> <small>(${x.points} ${t().points})</small><br>${gameText(x.desc)}</div>`;
	}
	return out;
}

// a scrolling box of changes, newest version first. without an id it lists everything, grouped under the things changed
function historyBox(id) {
	const rows = (W.history || []).filter(h => !id || h.ids.includes(id));
	if (!rows.length) return '';
	const line = h => `<li><b class="kind ${h.kind}">${t().kinds[h.kind]}</b> ${esc(h[lang])}</li>`;
	const name = x => `<a href="${link(x)}">${icon(pages[x].entry || pages[x].art, 20)}${esc(pages[x].title)}</a>`;
	let out = '';
	for (const v of [...new Set(rows.map(h => h.v))]) {
		const inVersion = rows.filter(h => h.v === v);
		out += `<h4>${esc(v.toUpperCase())}</h4><ul>`;
		if (id) {
			out += inVersion.map(line).join('');
		} else {
			for (const key of [...new Set(inVersion.map(h => h.ids.join(' ')))]) {
				const lines = inVersion.filter(h => h.ids.join(' ') === key);
				if (!key) out += lines.map(line).join('');
				else out += `<li><span class="targets">${lines[0].ids.map(name).join(' ')}</span><ul>${lines.map(line).join('')}</ul></li>`;
			}
		}
		out += '</ul>';
	}
	return (id ? `<h2>${t().history}</h2><p><a href="${link('patch-history')}">${t().history} »</a></p>` : '')
		+ `<div class="history${id ? '' : ' all'}">${out}</div>`;
}

function entryPage(p) {
	const e = p.entry;
	const info = e['info_' + lang] || {};
	const desc = (e[lang] || e.en).desc;
	let out = `<div class="window"><div class="name">${icon(e, 48)}${esc(p.title)}</div>${gameText(desc)}</div>`;

	// the label list is also the order they show in
	const stats = Object.keys(t().stats).filter(k => e.stats && k in e.stats).map(k => [t().stats[k], e.stats[k]]);
	if (e.kind === 'mob') stats.push([t().props, (e.props || []).map(x => t().prop[x] || x).join(', ') || '-']);
	if (e.scaled) out += `<p><i>${t().scaled}</i></p>`;
	if (stats.length) out += `<dl class="stats">${stats.map(([k, v]) => `<div><dt>${esc(k)}</dt><dd>${esc(v)}</dd></div>`).join('')}</dl>`;
	if (info.ability) out += `<p class="extra"><b>${t().ability}:</b> ${esc(info.ability)}</p>`;
	if (info.drops && info.drops.length) out += `<p class="extra"><b>${t().drops}:</b> ${info.drops.map(esc).join('; ')}</p>`;
	out += '<div id="body">' + (p.body ? markdown(p.body) : `<p><i>${t().nopage}</i></p>`) + '</div>';
	if (e.subclasses) out += `<h2>${t().subclasses}</h2><div class="cards">${e.subclasses.map(id => pages[id] ? card(pages[id]) : '').join('')}</div>`;
	const abilities = e['abilities_' + lang];
	if (abilities && abilities.length) {
		out += `<h2>${t().abilities}</h2>` + abilities.map(a => `<h3>${esc(a.name)}</h3><p>${gameText(a.desc)}</p>${a.talents.map(x => `<div class="talent"><b>${esc(x.name)}</b><br>${gameText(x.desc)}</div>`).join('')}`).join('');
	}
	const talents = e['talents_' + lang];
	if (talents && talents.length) out += `<h2>${t().talents}</h2>${talentList(talents)}`;
	return out;
}

function contents() {
	const heads = [...document.querySelectorAll('#page .article h2, #page .article h3')];
	if (heads.filter(h => h.tagName === 'H2').length < 3) return;
	const toc = document.createElement('div');
	toc.className = 'toc';
	toc.innerHTML = `<b>${t().contents}</b>`;
	heads.forEach((h, i) => {
		h.id = 'h' + i;
		if (h.tagName === 'H3' && heads.length > 14) return;
		const a = document.createElement('a');
		a.textContent = h.textContent;
		a.className = h.tagName === 'H3' ? 'sub' : '';
		a.href = '#';
		a.onclick = ev => { ev.preventDefault(); h.scrollIntoView({ behavior: 'smooth' }); };
		toc.appendChild(a);
	});
	($('#body') || $('#page .article')).before(toc);
}

function render() {
	const route = decodeURIComponent(location.hash.slice(2));
	const main = $('#page');
	const byCat = {};
	for (const p of Object.values(pages)) (byCat[p.cat] = byCat[p.cat] || []).push(p);

	let current = '';
	if (!route) {
		document.title = 'Orange Pixel Dungeon Wiki';
		let out = `<div class="hero"><h1>Orange Pixel Dungeon Wiki</h1><div>${t().tagline}</div></div>`;
		for (const [s, names] of Object.entries(SECTIONS)) {
			out += `<h2>${names[lang === 'en' ? 0 : 1]}</h2><div class="cards">`;
			for (const [c, v] of Object.entries(CATS)) {
				if (v[0] === s && byCat[c]) out += `<a class="card" href="#/c/${c}"><span class="iconbox">${icon((byCat[c].map(p => p.entry || p.art).find(e => e && e.icon)), 32)}</span><span>${esc(catName(c))}<small>${byCat[c].length}</small></span></a>`;
			}
			out += '</div>';
		}
		main.innerHTML = out;
	} else if (route.startsWith('c/')) {
		current = route.slice(2);
		const list = byCat[current] || [];
		document.title = catName(current) + ' | OPD Wiki';
		const topics = list.filter(p => !p.entry);
		const things = list.filter(p => p.entry);
		main.innerHTML = `<div class="crumbs"><a href="#/">${t().home}</a></div><h1>${esc(catName(current))}</h1>`
			+ (topics.length ? `<div class="cards">${topics.map(card).join('')}</div><br>` : '')
			+ `<div class="cards">${things.map(card).join('')}</div>`;
	} else if (pages[route]) {
		const p = pages[route];
		current = p.cat;
		document.title = p.title + ' | OPD Wiki';
		main.innerHTML = `<div class="crumbs"><a href="#/">${t().home}</a> › <a href="#/c/${p.cat}">${esc(catName(p.cat))}</a></div><h1>${esc(p.title)}</h1>`
			+ `<div class="article">${p.entry ? entryPage(p) : markdown(p.body)}${historyBox(p.id === 'patch-history' ? '' : p.id)}</div>`;
		contents();
	} else {
		main.innerHTML = `<h1>${t().missing}</h1><p><a href="#/">${t().home}</a></p>`;
	}

	let nav = '';
	for (const [s, names] of Object.entries(SECTIONS)) {
		nav += `<h4>${names[lang === 'en' ? 0 : 1]}</h4>`;
		for (const [c, v] of Object.entries(CATS)) {
			if (v[0] === s && byCat[c]) nav += `<a href="#/c/${c}" class="${c === current ? 'on' : ''}">${esc(catName(c))}<small>${byCat[c].length}</small></a>`;
		}
	}
	$('#nav').innerHTML = nav;
	document.body.classList.remove('menu');
	window.scrollTo(0, 0);
}

let picked = 0;
function showResults() {
	const box = $('#results');
	const q = $('#search').value.trim();
	if (!q) { box.hidden = true; return; }
	const hits = find(q).slice(0, 20);
	picked = 0;
	box.innerHTML = hits.map((h, i) => {
		const at = Math.max(0, h.x.folded.indexOf(h.word) - 30);
		return `<a href="${link(h.x.p.id)}" class="${i === 0 ? 'on' : ''}"><span class="iconbox">${icon(h.x.p.entry || h.x.p.art, 32)}</span><span>${esc(h.x.p.title)}<small>${esc(catName(h.x.p.cat))} · ${esc(h.x.text.slice(at, at + 80))}</small></span></a>`;
	}).join('') || `<div class="none">${t().none}</div>`;
	box.hidden = false;
}

function closeResults() {
	$('#results').hidden = true;
	$('#search').value = '';
	$('#search').blur();
}

$('#search').addEventListener('input', showResults);
$('#search').addEventListener('focus', showResults);
$('#search').addEventListener('keydown', ev => {
	const links = [...document.querySelectorAll('#results a')];
	if (ev.key === 'Escape') closeResults();
	if (!links.length) return;
	if (ev.key === 'ArrowDown' || ev.key === 'ArrowUp') {
		ev.preventDefault();
		links[picked].classList.remove('on');
		picked = (picked + (ev.key === 'ArrowDown' ? 1 : links.length - 1)) % links.length;
		links[picked].classList.add('on');
		links[picked].scrollIntoView({ block: 'nearest' });
	}
	if (ev.key === 'Enter') {
		ev.preventDefault();
		location.hash = links[picked].getAttribute('href');
		closeResults();
	}
});
$('#results').addEventListener('click', ev => { if (ev.target.closest('a')) closeResults(); });
document.addEventListener('click', ev => { if (!ev.target.closest('#searchbox')) $('#results').hidden = true; });
document.addEventListener('keydown', ev => {
	if ((ev.key === '/' && document.activeElement !== $('#search')) || (ev.key === 'k' && (ev.ctrlKey || ev.metaKey))) {
		ev.preventDefault();
		$('#search').focus();
	}
});

function applyLang() {
	document.documentElement.lang = lang;
	$('#lang').textContent = lang === 'en' ? 'Tiếng Việt' : 'English';
	$('#search').placeholder = t().search;
	$('#foot').textContent = t().foot;
	collect();
	render();
}
$('#lang').onclick = () => { lang = lang === 'en' ? 'vi' : 'en'; store.set('lang', lang); applyLang(); };
$('#menu').onclick = () => document.body.classList.toggle('menu');
$('#theme').onclick = () => {
	const light = document.documentElement.dataset.theme !== 'light';
	document.documentElement.dataset.theme = light ? 'light' : 'dark';
	store.set('theme', light ? 'light' : 'dark');
};
document.documentElement.dataset.theme = store.get('theme') || 'dark';
window.addEventListener('hashchange', render);
applyLang();
