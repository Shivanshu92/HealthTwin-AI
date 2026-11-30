# Research Paper Reference Verification

## Verification method

Bibliographic metadata was checked against the publication's original publisher or proceedings page, an official institutional source, or a DOI registration record. DOI strings are included only where the corresponding record was checked. Reference [9] omits page numbers because the inspected official record did not verify a page range. The project-specific Pima dataset mirror was not treated as an authoritative publication or dataset citation.

## Reference-by-reference checklist

| No. | Reference | Authoritative source checked | Verified fields and notes |
|---|---|---|---|
| [1] | Jones et al., “Characterising the Digital Twin: A systematic literature review” | [Crossref DOI record](https://doi.org/10.1016/j.cirpj.2020.02.002) and publisher record | Title, authors, journal, volume, pages, year, and DOI checked. |
| [2] | Fuller et al., “Digital Twin: Enabling Technologies, Challenges and Open Research” | [Crossref DOI record](https://doi.org/10.1109/ACCESS.2020.2998358) and IEEE publication record | Title, authors, journal, volume, pages, year, and DOI checked. |
| [3] | Kamel Boulos and Zhang, “Digital Twins: From Personalised Medicine to Precision Public Health” | [Crossref DOI record](https://doi.org/10.3390/jpm11080745) and publisher record | Title, authors, journal, volume, issue, article number, year, and DOI checked. |
| [4] | World Health Organization, *Global Strategy on Digital Health 2020–2025* | [WHO publication page](https://www.who.int/publications/i/item/9789240020924) | Official title, institutional author, year, and ISBN checked. |
| [5] | World Health Organization, *Ethics and Governance of Artificial Intelligence for Health: WHO Guidance* | [WHO publication page](https://www.who.int/publications/i/item/9789240029200) | Official title, institutional author, year, and ISBN checked. |
| [6] | Pedregosa et al., “Scikit-learn: Machine Learning in Python” | [Journal of Machine Learning Research article](https://www.jmlr.org/papers/v12/pedregosa11a.html) | Title, authors, journal, volume, issue, pages, and year checked. |
| [7] | Detrano et al., “International application of a new probability algorithm for the diagnosis of coronary artery disease” | [Crossref DOI record](https://doi.org/10.1016/0002-9149(89)90524-9) and publisher record | Title, authors, journal, volume, issue, pages, year, and DOI checked. |
| [8] | UCI Machine Learning Repository, “Heart Disease” dataset | [Official UCI dataset page](https://archive.ics.uci.edu/dataset/45/heart+disease) and [DataCite DOI record](https://doi.org/10.24432/C52P4X) | Dataset title, repository publisher, and DOI checked. UCI is cited as the dataset publisher; no individual creator is asserted. |
| [9] | Lundberg and Lee, “A Unified Approach to Interpreting Model Predictions” | [Official NeurIPS proceedings record](https://proceedings.neurips.cc/paper/2017/hash/8a20a8621978632d76c43dfd28b67767-Abstract.html) | Title, authors, proceedings, and year checked. No page range is included because it was not confirmed from the inspected record. |
| [10] | Jones, Bradley, and Sakimura, RFC 7519, “JSON Web Token (JWT)” | [RFC Editor](https://www.rfc-editor.org/rfc/rfc7519) | RFC number, authors, title, issuing body, month, and year checked. |

## Dataset provenance boundary

The project's diabetes-data downloader points to a mutable third-party GitHub mirror rather than a pinned, authoritative dataset record. The available evaluation manifest does not include input file hashes. Accordingly, the paper omits the historical numerical model metrics: the exact dataset version and its linkage to the recorded evaluation could not be established to the standard required by the author's instructions. The UCI Heart Disease reference identifies the authoritative collection but does not establish that the mutable mirror used for a particular historical run was byte-for-byte identical to it.

No Pima-specific external reference was added because the project's mirror alone does not establish original dataset provenance. No citation, DOI, author, metric, or page range has been fabricated.
